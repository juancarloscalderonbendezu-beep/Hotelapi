package com.universidad.hotel.service;

import com.universidad.hotel.dto.Dtos.*;
import com.universidad.hotel.entity.*;
import com.universidad.hotel.exception.ApiException;
import com.universidad.hotel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservaService {
    private static final LocalTime CHECK_IN = LocalTime.of(14, 0);
    private static final LocalTime CHECK_OUT = LocalTime.of(12, 0);

    private final ReservaRepository reservas;
    private final PagoRepository pagos;
    private final HabitacionRepository habitaciones;
    private final ClienteRepository clientes;
    private final UsuarioRepository usuarios;

    // ============ Disponibilidad (publica) ============
    @Transactional(readOnly = true)
    public List<Habitacion> disponibles(LocalDate entrada, LocalDate salida) {
        validarNoches(entrada, salida);
        return habitaciones.disponibles(entrada.atTime(CHECK_IN), salida.atTime(CHECK_OUT), Reserva.Estado.CANCELADA);
    }

    // ============ Crear reserva + pago pendiente (una sola transaccion) ============
    @Transactional
    public ReservaResponse crear(String email, ReservaRequest req) {
        Cliente cliente = clientes.findByUsuarioEmail(email).orElseGet(() -> crearFichaCliente(email));

        // Bloquea la habitacion: dos personas no pueden reservar el mismo horario a la vez
        Habitacion hab = habitaciones.findByIdForUpdate(req.habitacionId())
                .filter(Habitacion::isEstado)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Habitación no encontrada"));

        LocalDateTime inicio, fin;
        BigDecimal total;
        if (req.porHora()) {
            if (hab.getPrecioHoraSoles() == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Esta habitación no se alquila por hora");
            }
            if (req.horaInicio() == null || req.horas() == null || req.horas() < 1 || req.horas() > 12) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Indique hora de inicio y entre 1 y 12 horas");
            }
            inicio = req.entrada().atTime(req.horaInicio());
            fin = inicio.plusHours(req.horas());
            if (inicio.isBefore(LocalDateTime.now())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "La hora de inicio ya pasó");
            }
            total = hab.getPrecioHoraSoles().multiply(BigDecimal.valueOf(req.horas()));
        } else {
            validarNoches(req.entrada(), req.salida());
            inicio = req.entrada().atTime(CHECK_IN);
            fin = req.salida().atTime(CHECK_OUT);
            long noches = ChronoUnit.DAYS.between(req.entrada(), req.salida());
            total = hab.getPrecioSoles().multiply(BigDecimal.valueOf(noches));
        }

        if (reservas.solapadas(hab.getId(), inicio, fin, Reserva.Estado.CANCELADA) > 0) {
            throw new ApiException(HttpStatus.CONFLICT, "La habitación no está disponible en ese horario");
        }

        Reserva r = new Reserva();
        r.setCodigo("RES-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        r.setCliente(cliente);
        r.setHabitacion(hab);
        r.setInicio(inicio);
        r.setFin(fin);
        r.setPorHora(req.porHora());
        r.setTotal(total);
        r.setEstado(Reserva.Estado.PENDIENTE);
        r = reservas.save(r);

        Pago p = new Pago();
        p.setReserva(r);
        p.setMetodo(req.metodoPago());
        p.setMonto(total);
        p.setEstado(Pago.Estado.PENDIENTE_CONFIRMAR);
        p.setReferencia(req.referenciaPago());
        p = pagos.save(p);

        return aRespuesta(r, p);
    }

    @Transactional(readOnly = true)
    public List<ReservaResponse> mias(String email) {
        return reservas.findByClienteUsuarioEmailOrderByCreadoEnDesc(email).stream()
                .map(r -> aRespuesta(r, pagos.findByReservaId(r.getId()).orElse(null))).toList();
    }

    @Transactional
    public ReservaResponse cancelarPropia(String email, Long id) {
        Reserva r = reservas.findById(id).orElseThrow(() -> noEncontrada());
        boolean esDuenio = r.getCliente().getUsuario() != null
                && email.equals(r.getCliente().getUsuario().getEmail());
        if (!esDuenio) throw noEncontrada(); // no revelar reservas ajenas
        if (r.getEstado() != Reserva.Estado.PENDIENTE) {
            throw new ApiException(HttpStatus.CONFLICT, "Solo se puede cancelar una reserva pendiente. Contacte al hotel.");
        }
        return cancelar(r);
    }

    // ============ Administracion ============
    @Transactional(readOnly = true)
    public List<ReservaResponse> todas() {
        return reservas.findAllByOrderByCreadoEnDesc().stream()
                .map(r -> aRespuesta(r, pagos.findByReservaId(r.getId()).orElse(null))).toList();
    }

    @Transactional
    public ReservaResponse cancelarAdmin(Long id) {
        Reserva r = reservas.findById(id).orElseThrow(() -> noEncontrada());
        if (r.getEstado() == Reserva.Estado.CANCELADA) {
            throw new ApiException(HttpStatus.CONFLICT, "La reserva ya está cancelada");
        }
        return cancelar(r);
    }

    @Transactional(readOnly = true)
    public List<PagoResponse> pagos(Pago.Estado estado) {
        List<Pago> lista = estado == null ? pagos.findAllByOrderByCreadoEnDesc()
                                          : pagos.findByEstadoOrderByCreadoEnDesc(estado);
        return lista.stream().map(this::aRespuesta).toList();
    }

    /** El administrador verifica el Yape/Plin/efectivo y confirma: pago CONFIRMADO + reserva CONFIRMADA. */
    @Transactional
    public PagoResponse confirmarPago(Long id) {
        Pago p = pagoPendiente(id);
        p.setEstado(Pago.Estado.CONFIRMADO);
        p.getReserva().setEstado(Reserva.Estado.CONFIRMADA);
        return aRespuesta(p);
    }

    /** Pago no valido: se rechaza y la reserva se cancela (la habitacion queda libre). */
    @Transactional
    public PagoResponse rechazarPago(Long id) {
        Pago p = pagoPendiente(id);
        p.setEstado(Pago.Estado.RECHAZADO);
        p.getReserva().setEstado(Reserva.Estado.CANCELADA);
        return aRespuesta(p);
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        LocalDate hoy = LocalDate.now();
        return new DashboardResponse(
                habitaciones.findByEstadoTrueOrderByPrecioSolesAsc().size(),
                reservas.countByEstado(Reserva.Estado.PENDIENTE),
                reservas.countByEstado(Reserva.Estado.CONFIRMADA),
                pagos.countByEstado(Pago.Estado.PENDIENTE_CONFIRMAR),
                pagos.sumaPorEstado(Pago.Estado.CONFIRMADO),
                reservas.countByInicioBetweenAndEstadoNot(hoy.atStartOfDay(), hoy.plusDays(1).atStartOfDay(),
                        Reserva.Estado.CANCELADA));
    }

    // ============ Auxiliares ============
    private ReservaResponse cancelar(Reserva r) {
        r.setEstado(Reserva.Estado.CANCELADA);
        Pago p = pagos.findByReservaId(r.getId()).orElse(null);
        if (p != null && p.getEstado() == Pago.Estado.PENDIENTE_CONFIRMAR) {
            p.setEstado(Pago.Estado.RECHAZADO);
        }
        return aRespuesta(r, p);
    }

    private Pago pagoPendiente(Long id) {
        Pago p = pagos.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Pago no encontrado"));
        if (p.getEstado() != Pago.Estado.PENDIENTE_CONFIRMAR) {
            throw new ApiException(HttpStatus.CONFLICT, "El pago ya fue procesado");
        }
        return p;
    }

    private void validarNoches(LocalDate entrada, LocalDate salida) {
        if (entrada == null || salida == null || !salida.isAfter(entrada)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La fecha de salida debe ser posterior a la de llegada");
        }
        if (entrada.isBefore(LocalDate.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La fecha de llegada no puede ser pasada");
        }
    }

    private Cliente crearFichaCliente(String email) {
        Usuario u = usuarios.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Sesión inválida"));
        Cliente c = new Cliente();
        c.setUsuario(u);
        c.setNombres(u.getNombres());
        c.setEmail(u.getEmail());
        return clientes.save(c);
    }

    private static ApiException noEncontrada() {
        return new ApiException(HttpStatus.NOT_FOUND, "Reserva no encontrada");
    }

    private ReservaResponse aRespuesta(Reserva r, Pago p) {
        return new ReservaResponse(r.getId(), r.getCodigo(), r.getHabitacion().getId(),
                r.getHabitacion().getNombre() + " " + r.getHabitacion().getNumero(),
                r.getCliente().getNombres(), r.getInicio(), r.getFin(), r.isPorHora(), r.getTotal(),
                r.getEstado().name(),
                p == null ? null : p.getMetodo().name(),
                p == null ? null : p.getEstado().name(),
                p == null ? null : p.getReferencia());
    }

    private PagoResponse aRespuesta(Pago p) {
        Reserva r = p.getReserva();
        Venta v = p.getVenta();
        Cliente c = r != null ? r.getCliente() : (v != null ? v.getCliente() : null);
        return new PagoResponse(p.getId(),
                r == null ? null : r.getId(),
                r == null ? null : r.getCodigo(),
                v == null ? null : v.getId(),
                c == null ? null : c.getNombres(),
                p.getMetodo().name(), p.getMonto(), p.getEstado().name(), p.getReferencia(), p.getCreadoEn());
    }
}

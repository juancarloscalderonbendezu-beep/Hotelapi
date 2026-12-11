package com.universidad.hotel.dto;

import com.universidad.hotel.entity.Categoria;
import com.universidad.hotel.entity.Pago;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class Dtos {
    private Dtos() {}

    // ---- Catalogo ----
    public record CategoriaRequest(@NotBlank String nombre, String descripcion,
                                   @NotNull Categoria.Tipo tipo, Boolean estado) {}

    public record HabitacionRequest(@NotBlank String numero,
                                    @NotBlank String nombre,
                                    @NotNull Long categoriaId,
                                    @NotNull @DecimalMin("0.01") BigDecimal precioSoles,
                                    @NotNull @DecimalMin("0.01") BigDecimal precioDolares,
                                    @DecimalMin("0.01") BigDecimal precioHoraSoles,
                                    @Min(1) int capacidad,
                                    String descripcion,
                                    String imagenUrl,
                                    Boolean estado) {}

    /** Cambio rapido de precios de una habitacion desde el dashboard. */
    public record PrecioRequest(@NotNull @DecimalMin("0.01") BigDecimal precioSoles,
                                @NotNull @DecimalMin("0.01") BigDecimal precioDolares,
                                @DecimalMin("0.01") BigDecimal precioHoraSoles) {}

    /** Producto: plato (lomo saltado), bebida (cerveza) u otro (hielo). stock null = sin control. */
    public record ProductoRequest(@NotBlank String nombre, String descripcion,
                                  @NotNull @DecimalMin("0.01") BigDecimal precio,
                                  @Min(0) Integer stock,
                                  String imagenUrl, @NotNull Long categoriaId, Boolean estado) {}

    public record PaqueteRequest(@NotBlank String nombre, String descripcion,
                                 @NotNull @DecimalMin("0.01") BigDecimal precio,
                                 @Min(1) Integer duracionDias, String imagenUrl, Boolean estado) {}

    // ---- Reservas y pagos ----
    public record ReservaRequest(@NotNull Long habitacionId,
                                 @NotNull LocalDate entrada,
                                 LocalDate salida,          // reserva por noche
                                 boolean porHora,
                                 LocalTime horaInicio,      // reserva por hora
                                 Integer horas,             // reserva por hora
                                 @NotNull Pago.Metodo metodoPago,
                                 String referenciaPago) {}

    public record ReservaResponse(Long id, String codigo, Long habitacionId, String habitacion,
                                  String cliente, LocalDateTime inicio, LocalDateTime fin,
                                  boolean porHora, BigDecimal total, String estado,
                                  String metodoPago, String estadoPago, String referenciaPago) {}

    /** reservaId/codigoReserva vienen null si el pago es de una venta, y ventaId si es de una reserva. */
    public record PagoResponse(Long id, Long reservaId, String codigoReserva, Long ventaId, String cliente,
                               String metodo, BigDecimal monto, String estado,
                               String referencia, LocalDateTime creadoEn) {}

    public record DashboardResponse(long habitacionesActivas, long reservasPendientes,
                                    long reservasConfirmadas, long pagosPendientes,
                                    BigDecimal ingresosConfirmados, long llegadasHoy) {}
}

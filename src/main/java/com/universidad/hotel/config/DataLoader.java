package com.universidad.hotel.config;

import com.universidad.hotel.entity.*;
import com.universidad.hotel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;

/**
 * Carga inicial (como el DataLoader de Barbales): permisos por modulo, roles ADMIN / RECEPCIONISTA /
 * CLIENTE, el administrador, un recepcionista de prueba y los datos de ejemplo del hotel.
 * Se puede ejecutar en cada arranque: solo crea lo que falta.
 */
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
    private final PermisoRepository permisoRepository;
    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final HabitacionRepository habitacionRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}") private String adminEmail;
    @Value("${app.admin.password}") private String adminPassword;
    @Value("${app.admin.nombres}") private String adminNombres;

    /** Modulo -> acciones. Cada par genera un permiso ACCION_MODULO (ej. VER_HABITACIONES). */
    private static final Map<String, List<String>> MODULOS = new LinkedHashMap<>();
    static {
        List<String> crud = List.of("VER", "CREAR", "EDITAR", "ELIMINAR");
        MODULOS.put("DASHBOARD", List.of("VER"));
        MODULOS.put("USUARIOS", crud);
        MODULOS.put("ROLES", crud);
        MODULOS.put("PERMISOS", crud);
        MODULOS.put("CLIENTES", crud);
        MODULOS.put("CATEGORIAS", crud);
        MODULOS.put("HABITACIONES", crud);
        MODULOS.put("PRODUCTOS", crud);
        MODULOS.put("PAQUETES", crud);
        MODULOS.put("RESERVAS", List.of("VER", "CREAR", "EDITAR", "CANCELAR"));
        MODULOS.put("PAGOS", List.of("VER", "CONFIRMAR", "RECHAZAR"));
        // Lo que hace un cliente desde la web con sus propias reservas
        MODULOS.put("MIS_RESERVAS", List.of("VER", "CREAR", "CANCELAR"));
    }

    @Override
    @Transactional
    public void run(String... args) {
        Map<String, Permiso> permisos = crearPermisos();

        // ============ ROL ADMIN: todos los permisos (se actualiza en cada arranque) ============
        Rol admin = rolRepository.findByNombre("ADMIN")
                .orElseGet(() -> new Rol("ADMIN", "Administrador del hotel - Acceso total"));
        admin.getPermisos().addAll(permisos.values());
        rolRepository.save(admin);

        // ============ ROL RECEPCIONISTA: operacion diaria (solo se crea la primera vez) ============
        crearRolSiNoExiste("RECEPCIONISTA", "Recepción - Reservas, pagos y clientes", permisos, List.of(
                "VER_DASHBOARD",
                "VER_CLIENTES", "CREAR_CLIENTES", "EDITAR_CLIENTES",
                "VER_CATEGORIAS", "VER_HABITACIONES", "VER_PRODUCTOS", "VER_PAQUETES",
                "VER_RESERVAS", "CREAR_RESERVAS", "EDITAR_RESERVAS", "CANCELAR_RESERVAS",
                "VER_PAGOS", "CONFIRMAR_PAGOS", "RECHAZAR_PAGOS"));

        // ============ ROL CLIENTE: el que se asigna al registrarse en la web ============
        crearRolSiNoExiste("CLIENTE", "Huésped registrado desde la web", permisos, List.of(
                "VER_MIS_RESERVAS", "CREAR_MIS_RESERVAS", "CANCELAR_MIS_RESERVAS"));

        // ============ USUARIOS INICIALES ============
        crearUsuarioSiNoExiste(adminEmail, adminPassword, adminNombres, "ADMIN");
        crearUsuarioSiNoExiste("recepcion@encantosol.pe", "Recepcion123", "Recepción Encanto Sol", "RECEPCIONISTA");

        // ============ DATOS DE EJEMPLO DEL HOTEL ============
        cargarCatalogoInicial();
    }

    private Map<String, Permiso> crearPermisos() {
        Map<String, Permiso> mapa = new LinkedHashMap<>();
        MODULOS.forEach((modulo, acciones) -> {
            for (String accion : acciones) {
                String nombre = accion + "_" + modulo;
                String descripcion = (accion.charAt(0) + accion.substring(1).toLowerCase()) + " "
                        + modulo.toLowerCase().replace('_', ' ');
                Permiso p = permisoRepository.findByNombre(nombre)
                        .orElseGet(() -> permisoRepository.save(new Permiso(nombre, descripcion, modulo)));
                mapa.put(nombre, p);
            }
        });
        return mapa;
    }

    private void crearRolSiNoExiste(String nombre, String descripcion, Map<String, Permiso> todos, List<String> permisos) {
        if (rolRepository.existsByNombre(nombre)) return;
        Rol rol = new Rol(nombre, descripcion);
        permisos.forEach(p -> rol.getPermisos().add(todos.get(p)));
        rolRepository.save(rol);
    }

    private void crearUsuarioSiNoExiste(String email, String password, String nombres, String rolNombre) {
        String correo = email.trim().toLowerCase();
        if (usuarioRepository.existsByEmail(correo)) return;
        Usuario u = new Usuario();
        u.setEmail(correo);
        u.setPassword(passwordEncoder.encode(password));
        u.setNombres(nombres);
        u.getRoles().add(rolRepository.findByNombre(rolNombre).orElseThrow());
        usuarioRepository.save(u);
    }

    private void cargarCatalogoInicial() {
        if (categoriaRepository.count() == 0) {
            for (String n : new String[]{"Simple", "Matrimonial", "Triple", "Jacuzzi"}) {
                categoriaRepository.save(new Categoria(n, Categoria.Tipo.HABITACION));
            }
            for (String n : new String[]{"Entradas", "Platos de fondo", "Postres", "Bebidas", "Otros"}) {
                categoriaRepository.save(new Categoria(n, Categoria.Tipo.PRODUCTO));
            }
        }
        if (habitacionRepository.count() == 0) {
            // Mismas habitaciones, precios e imagenes que estaban escritos a mano en Inicio.html.
            // El precio por hora es un valor de EJEMPLO: ajustalo desde el dashboard.
            crearHabitacion("101", "Simple", "60", "20", "20", 1, "Captura de pantalla 2026-09-02 133727.png");
            crearHabitacion("102", "Matrimonial", "90", "30", "30", 2, "Captura de pantalla 2026-09-02 133916.png");
            crearHabitacion("103", "Triple", "150", "50", "50", 3, "Captura de pantalla 2026-09-02 133829.png");
            crearHabitacion("104", "Jacuzzi", "180", "70", "60", 2, "Captura de pantalla 2026-09-02 134007.png");
            crearHabitacion("105", "Matrimonial", "90", "30", "30", 2, "Captura de pantalla 2026-09-02 133916.png");
            crearHabitacion("106", "Matrimonial", "90", "30", "30", 2, "Captura de pantalla 2026-09-02 133916.png");
        }
    }

    private void crearHabitacion(String numero, String categoria, String soles, String dolares,
                                 String porHora, int capacidad, String imagen) {
        Habitacion h = new Habitacion();
        h.setNumero(numero);
        h.setNombre(categoria);
        h.setCategoria(categoriaRepository.findByTipoAndEstadoTrueOrderByNombreAsc(Categoria.Tipo.HABITACION).stream()
                .filter(c -> c.getNombre().equals(categoria)).findFirst().orElseThrow());
        h.setPrecioSoles(new BigDecimal(soles));
        h.setPrecioDolares(new BigDecimal(dolares));
        h.setPrecioHoraSoles(new BigDecimal(porHora));
        h.setCapacidad(capacidad);
        h.setImagenUrl(imagen);
        habitacionRepository.save(h);
    }
}

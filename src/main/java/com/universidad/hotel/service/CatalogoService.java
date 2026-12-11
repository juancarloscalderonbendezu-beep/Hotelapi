package com.universidad.hotel.service;

import com.universidad.hotel.dto.Dtos.*;
import com.universidad.hotel.entity.*;
import com.universidad.hotel.exception.ApiException;
import com.universidad.hotel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** CRUD de categorias, habitaciones, productos y paquetes. El "borrado" es logico (estado = false). */
@Service
@RequiredArgsConstructor
public class CatalogoService {
    private final CategoriaRepository categorias;
    private final HabitacionRepository habitaciones;
    private final ProductoRepository productos;
    private final PaqueteRepository paquetes;

    private static ApiException noEncontrado(String que) {
        return new ApiException(HttpStatus.NOT_FOUND, que + " no encontrado");
    }

    private Categoria categoria(Long id, Categoria.Tipo esperado) {
        Categoria c = categorias.findById(id).orElseThrow(() -> noEncontrado("Categoría"));
        if (c.getTipo() != esperado) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La categoría debe ser de tipo " + esperado);
        }
        return c;
    }

    // ================= CATEGORIAS =================
    @Transactional(readOnly = true)
    public List<Categoria> categoriasActivas(Categoria.Tipo tipo) {
        return tipo == null ? categorias.findByEstadoTrueOrderByTipoAscNombreAsc()
                            : categorias.findByTipoAndEstadoTrueOrderByNombreAsc(tipo);
    }

    @Transactional(readOnly = true)
    public List<Categoria> categoriasTodas() { return categorias.findAllByOrderByTipoAscNombreAsc(); }

    @Transactional
    public Categoria crearCategoria(CategoriaRequest r) {
        Categoria c = new Categoria();
        aplicar(c, r);
        return categorias.save(c);
    }

    @Transactional
    public Categoria actualizarCategoria(Long id, CategoriaRequest r) {
        Categoria c = categorias.findById(id).orElseThrow(() -> noEncontrado("Categoría"));
        aplicar(c, r);
        return categorias.save(c);
    }

    @Transactional
    public void desactivarCategoria(Long id) {
        Categoria c = categorias.findById(id).orElseThrow(() -> noEncontrado("Categoría"));
        c.setEstado(false);
    }

    private void aplicar(Categoria c, CategoriaRequest r) {
        c.setNombre(r.nombre().trim());
        c.setDescripcion(r.descripcion());
        c.setTipo(r.tipo());
        if (r.estado() != null) c.setEstado(r.estado());
    }

    // ================= HABITACIONES =================
    @Transactional(readOnly = true)
    public List<Habitacion> habitacionesActivas() { return habitaciones.findByEstadoTrueOrderByPrecioSolesAsc(); }

    @Transactional(readOnly = true)
    public List<Habitacion> habitacionesTodas() { return habitaciones.findAllByOrderByNumeroAsc(); }

    @Transactional(readOnly = true)
    public Habitacion habitacionActiva(Long id) {
        return habitaciones.findById(id).filter(Habitacion::isEstado)
                .orElseThrow(() -> noEncontrado("Habitación"));
    }

    @Transactional
    public Habitacion crearHabitacion(HabitacionRequest r) {
        if (habitaciones.existsByNumero(r.numero().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe una habitación con ese número");
        }
        Habitacion h = new Habitacion();
        aplicar(h, r);
        return habitaciones.save(h);
    }

    @Transactional
    public Habitacion actualizarHabitacion(Long id, HabitacionRequest r) {
        Habitacion h = habitaciones.findById(id).orElseThrow(() -> noEncontrado("Habitación"));
        if (!h.getNumero().equals(r.numero().trim()) && habitaciones.existsByNumero(r.numero().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe una habitación con ese número");
        }
        aplicar(h, r);
        return habitaciones.save(h);
    }

    /** Cambio de precio sin tocar el resto de datos. */
    @Transactional
    public Habitacion cambiarPrecio(Long id, PrecioRequest r) {
        Habitacion h = habitaciones.findById(id).orElseThrow(() -> noEncontrado("Habitación"));
        h.setPrecioSoles(r.precioSoles());
        h.setPrecioDolares(r.precioDolares());
        h.setPrecioHoraSoles(r.precioHoraSoles());
        return h;
    }

    @Transactional
    public void desactivarHabitacion(Long id) {
        habitaciones.findById(id).orElseThrow(() -> noEncontrado("Habitación")).setEstado(false);
    }

    private void aplicar(Habitacion h, HabitacionRequest r) {
        h.setNumero(r.numero().trim());
        h.setNombre(r.nombre().trim());
        h.setCategoria(categoria(r.categoriaId(), Categoria.Tipo.HABITACION));
        h.setPrecioSoles(r.precioSoles());
        h.setPrecioDolares(r.precioDolares());
        h.setPrecioHoraSoles(r.precioHoraSoles());
        h.setCapacidad(r.capacidad());
        h.setDescripcion(r.descripcion());
        h.setImagenUrl(r.imagenUrl());
        if (r.estado() != null) h.setEstado(r.estado());
    }

    // ================= PRODUCTOS (platos, bebidas, otros) =================
    @Transactional(readOnly = true)
    public List<Producto> productosActivos() { return productos.findByEstadoTrueOrderByNombreAsc(); }

    @Transactional(readOnly = true)
    public List<Producto> productosTodos() { return productos.findAllByOrderByNombreAsc(); }

    @Transactional
    public Producto crearProducto(ProductoRequest r) {
        Producto p = new Producto();
        aplicar(p, r);
        return productos.save(p);
    }

    @Transactional
    public Producto actualizarProducto(Long id, ProductoRequest r) {
        Producto p = productos.findById(id).orElseThrow(() -> noEncontrado("Producto"));
        aplicar(p, r);
        return productos.save(p);
    }

    @Transactional
    public void desactivarProducto(Long id) {
        productos.findById(id).orElseThrow(() -> noEncontrado("Producto")).setEstado(false);
    }

    private void aplicar(Producto p, ProductoRequest r) {
        p.setNombre(r.nombre().trim());
        p.setDescripcion(r.descripcion());
        p.setPrecio(r.precio());
        p.setStock(r.stock());
        p.setImagenUrl(r.imagenUrl());
        p.setCategoria(categoria(r.categoriaId(), Categoria.Tipo.PRODUCTO));
        if (r.estado() != null) p.setEstado(r.estado());
    }

    // ================= PAQUETES TURISTICOS =================
    @Transactional(readOnly = true)
    public List<PaqueteTuristico> paquetesActivos() { return paquetes.findByEstadoTrueOrderByNombreAsc(); }

    @Transactional(readOnly = true)
    public List<PaqueteTuristico> paquetesTodos() { return paquetes.findAllByOrderByNombreAsc(); }

    @Transactional
    public PaqueteTuristico crearPaquete(PaqueteRequest r) {
        PaqueteTuristico p = new PaqueteTuristico();
        aplicar(p, r);
        return paquetes.save(p);
    }

    @Transactional
    public PaqueteTuristico actualizarPaquete(Long id, PaqueteRequest r) {
        PaqueteTuristico p = paquetes.findById(id).orElseThrow(() -> noEncontrado("Paquete"));
        aplicar(p, r);
        return paquetes.save(p);
    }

    @Transactional
    public void desactivarPaquete(Long id) {
        paquetes.findById(id).orElseThrow(() -> noEncontrado("Paquete")).setEstado(false);
    }

    private void aplicar(PaqueteTuristico p, PaqueteRequest r) {
        p.setNombre(r.nombre().trim());
        p.setDescripcion(r.descripcion());
        p.setPrecio(r.precio());
        p.setDuracionDias(r.duracionDias());
        p.setImagenUrl(r.imagenUrl());
        if (r.estado() != null) p.setEstado(r.estado());
    }
}

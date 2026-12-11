package com.universidad.hotel.controller;

import com.universidad.hotel.dto.Dtos.*;
import com.universidad.hotel.entity.*;
import com.universidad.hotel.service.CatalogoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** CRUD del dashboard (solo ADMIN, ver SecurityConfig). DELETE = desactivar (borrado logico). */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminCatalogoController {
    private final CatalogoService s;

    // ---- Categorias ----
    @GetMapping("/categorias") public List<Categoria> categorias() { return s.categoriasTodas(); }

    @PostMapping("/categorias") @ResponseStatus(HttpStatus.CREATED)
    public Categoria crearCategoria(@Valid @RequestBody CategoriaRequest r) { return s.crearCategoria(r); }

    @PutMapping("/categorias/{id}")
    public Categoria actualizarCategoria(@PathVariable Long id, @Valid @RequestBody CategoriaRequest r) {
        return s.actualizarCategoria(id, r);
    }

    @DeleteMapping("/categorias/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrarCategoria(@PathVariable Long id) { s.desactivarCategoria(id); }

    // ---- Habitaciones ----
    @GetMapping("/habitaciones") public List<Habitacion> habitaciones() { return s.habitacionesTodas(); }

    @PostMapping("/habitaciones") @ResponseStatus(HttpStatus.CREATED)
    public Habitacion crearHabitacion(@Valid @RequestBody HabitacionRequest r) { return s.crearHabitacion(r); }

    @PutMapping("/habitaciones/{id}")
    public Habitacion actualizarHabitacion(@PathVariable Long id, @Valid @RequestBody HabitacionRequest r) {
        return s.actualizarHabitacion(id, r);
    }

    @PatchMapping("/habitaciones/{id}/precio")
    public Habitacion cambiarPrecio(@PathVariable Long id, @Valid @RequestBody PrecioRequest r) {
        return s.cambiarPrecio(id, r);
    }

    @DeleteMapping("/habitaciones/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrarHabitacion(@PathVariable Long id) { s.desactivarHabitacion(id); }

    // ---- Productos ----
    @GetMapping("/productos") public List<Producto> productos() { return s.productosTodos(); }

    @PostMapping("/productos") @ResponseStatus(HttpStatus.CREATED)
    public Producto crearProducto(@Valid @RequestBody ProductoRequest r) { return s.crearProducto(r); }

    @PutMapping("/productos/{id}")
    public Producto actualizarProducto(@PathVariable Long id, @Valid @RequestBody ProductoRequest r) {
        return s.actualizarProducto(id, r);
    }

    @DeleteMapping("/productos/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrarProducto(@PathVariable Long id) { s.desactivarProducto(id); }

    // ---- Paquetes turisticos ----
    @GetMapping("/paquetes") public List<PaqueteTuristico> paquetes() { return s.paquetesTodos(); }

    @PostMapping("/paquetes") @ResponseStatus(HttpStatus.CREATED)
    public PaqueteTuristico crearPaquete(@Valid @RequestBody PaqueteRequest r) { return s.crearPaquete(r); }

    @PutMapping("/paquetes/{id}")
    public PaqueteTuristico actualizarPaquete(@PathVariable Long id, @Valid @RequestBody PaqueteRequest r) {
        return s.actualizarPaquete(id, r);
    }

    @DeleteMapping("/paquetes/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrarPaquete(@PathVariable Long id) { s.desactivarPaquete(id); }
}

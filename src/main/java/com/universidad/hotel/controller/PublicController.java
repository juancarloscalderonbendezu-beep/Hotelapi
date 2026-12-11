package com.universidad.hotel.controller;

import com.universidad.hotel.entity.*;
import com.universidad.hotel.service.CatalogoService;
import com.universidad.hotel.service.ReservaService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

/** Lecturas publicas: lo que ve cualquier visitante de la web (solo registros activos). */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PublicController {
    private final CatalogoService catalogo;
    private final ReservaService reservas;

    @GetMapping("/habitaciones")
    public List<Habitacion> habitaciones() { return catalogo.habitacionesActivas(); }

    @GetMapping("/habitaciones/disponibles")
    public List<Habitacion> disponibles(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate entrada,
                                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate salida) {
        return reservas.disponibles(entrada, salida);
    }

    @GetMapping("/habitaciones/{id}")
    public Habitacion habitacion(@PathVariable Long id) { return catalogo.habitacionActiva(id); }

    @GetMapping("/productos")
    public List<Producto> productos() { return catalogo.productosActivos(); }

    @GetMapping("/paquetes")
    public List<PaqueteTuristico> paquetes() { return catalogo.paquetesActivos(); }

    @GetMapping("/categorias")
    public List<Categoria> categorias(@RequestParam(required = false) Categoria.Tipo tipo) {
        return catalogo.categoriasActivas(tipo);
    }
}

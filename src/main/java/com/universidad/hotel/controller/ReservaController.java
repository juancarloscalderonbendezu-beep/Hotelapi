package com.universidad.hotel.controller;

import com.universidad.hotel.dto.Dtos.*;
import com.universidad.hotel.service.ReservaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Reservas del usuario autenticado (CLIENTE o ADMIN). */
@RestController
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
public class ReservaController {
    private final ReservaService reservas;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResponse crear(Authentication a, @Valid @RequestBody ReservaRequest r) {
        return reservas.crear(a.getName(), r);
    }

    @GetMapping("/mias")
    public List<ReservaResponse> mias(Authentication a) { return reservas.mias(a.getName()); }

    @PutMapping("/{id}/cancelar")
    public ReservaResponse cancelar(Authentication a, @PathVariable Long id) {
        return reservas.cancelarPropia(a.getName(), id);
    }
}

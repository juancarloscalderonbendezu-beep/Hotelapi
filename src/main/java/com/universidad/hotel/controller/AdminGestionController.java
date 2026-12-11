package com.universidad.hotel.controller;

import com.universidad.hotel.dto.Dtos.*;
import com.universidad.hotel.entity.Pago;
import com.universidad.hotel.service.ReservaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Resumen, reservas y confirmacion de pagos (solo ADMIN). */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminGestionController {
    private final ReservaService reservas;

    @GetMapping("/dashboard")
    public DashboardResponse dashboard() { return reservas.dashboard(); }

    @GetMapping("/reservas")
    public List<ReservaResponse> reservas() { return reservas.todas(); }

    @PutMapping("/reservas/{id}/cancelar")
    public ReservaResponse cancelar(@PathVariable Long id) { return reservas.cancelarAdmin(id); }

    @GetMapping("/pagos")
    public List<PagoResponse> pagos(@RequestParam(required = false) Pago.Estado estado) {
        return reservas.pagos(estado);
    }

    @PutMapping("/pagos/{id}/confirmar")
    public PagoResponse confirmar(@PathVariable Long id) { return reservas.confirmarPago(id); }

    @PutMapping("/pagos/{id}/rechazar")
    public PagoResponse rechazar(@PathVariable Long id) { return reservas.rechazarPago(id); }
}

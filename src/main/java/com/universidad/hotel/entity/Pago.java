package com.universidad.hotel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Pago de una reserva O de una venta (exactamente una de las dos). Todo se cobra antes del servicio.
 * No se guardan datos de tarjeta: solo metodo, monto y el numero de operacion que informa el cliente.
 */
@Entity
@Table(name = "pagos")
@Getter @Setter @NoArgsConstructor
public class Pago {
    public enum Metodo { YAPE, PLIN, TARJETA, EFECTIVO }
    public enum Estado { PENDIENTE_CONFIRMAR, CONFIRMADO, RECHAZADO }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "reserva_id", unique = true)
    private Reserva reserva;

    @OneToOne
    @JoinColumn(name = "venta_id", unique = true)
    private Venta venta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Metodo metodo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private Estado estado = Estado.PENDIENTE_CONFIRMAR;

    @Column(length = 60)
    private String referencia; // numero de operacion Yape/Plin, etc.

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    @PrePersist @PreUpdate
    private void validarDestino() {
        if ((reserva == null) == (venta == null)) {
            throw new IllegalStateException("El pago debe pertenecer a una reserva o a una venta, no a ambas ni a ninguna");
        }
    }
}

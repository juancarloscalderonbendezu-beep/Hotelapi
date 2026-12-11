package com.universidad.hotel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Venta de productos en el mostrador. Se cobra antes de entregar,
 * por eso nace como PAGADA junto con su Pago.
 */
@Entity
@Table(name = "ventas")
@Getter @Setter @NoArgsConstructor
public class Venta {
    public enum Estado { PAGADA, ANULADA }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente; // opcional: puede comprar alguien no registrado

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario; // quien registro la venta

    @ManyToOne
    @JoinColumn(name = "reserva_id")
    private Reserva reserva; // opcional: si el comprador esta hospedado

    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado = Estado.PAGADA;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleVenta> detalles = new ArrayList<>();

    /** Agrega un detalle y actualiza el total. */
    public void agregarDetalle(DetalleVenta detalle) {
        detalle.setVenta(this);
        detalles.add(detalle);
        total = total.add(detalle.getSubtotal());
    }
}
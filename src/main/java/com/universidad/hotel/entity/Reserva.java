package com.universidad.hotel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Toda reserva (por noche o por hora) se guarda como un intervalo [inicio, fin).
 * Asi la validacion de disponibilidad es una sola: que no se solapen intervalos.
 */
@Entity
@Table(name = "reservas")
@Getter @Setter @NoArgsConstructor
public class Reserva {
    public enum Estado { PENDIENTE, CONFIRMADA, CANCELADA }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "habitacion_id")
    private Habitacion habitacion;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false)
    private LocalDateTime fin;

    @Column(name = "por_hora", nullable = false)
    private boolean porHora;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total; // en soles

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado = Estado.PENDIENTE;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();
}

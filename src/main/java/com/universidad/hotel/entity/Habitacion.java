package com.universidad.hotel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "habitaciones")
@Getter @Setter @NoArgsConstructor
public class Habitacion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String numero;

    @Column(nullable = false, length = 80)
    private String nombre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @Column(name = "precio_soles", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioSoles;

    @Column(name = "precio_dolares", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioDolares;

    @Column(name = "precio_hora_soles", precision = 10, scale = 2)
    private BigDecimal precioHoraSoles; // null = no se alquila por hora

    @Column(nullable = false)
    private int capacidad;

    @Column(length = 500)
    private String descripcion;

    @Column(name = "imagen_url", length = 300)
    private String imagenUrl;

    @Column(nullable = false)
    private boolean estado = true;
}

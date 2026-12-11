package com.universidad.hotel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Accion concreta que se puede hacer en el sistema (VER_HABITACIONES, CONFIRMAR_PAGOS, ...). */
@Entity
@Table(name = "permisos")
@Getter @Setter @NoArgsConstructor
public class Permiso {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String nombre;

    @Column(length = 150)
    private String descripcion;

    @Column(nullable = false, length = 40)
    private String modulo; // HABITACIONES, RESERVAS, PAGOS, ...

    @Column(nullable = false)
    private boolean estado = true;

    public Permiso(String nombre, String descripcion, String modulo) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.modulo = modulo;
    }
}

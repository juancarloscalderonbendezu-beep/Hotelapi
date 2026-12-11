package com.universidad.hotel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "categorias",
       uniqueConstraints = @UniqueConstraint(columnNames = {"nombre", "tipo"}))
@Getter @Setter @NoArgsConstructor
public class Categoria {
    public enum Tipo { HABITACION, PRODUCTO }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(length = 200)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Tipo tipo;

    @Column(nullable = false)
    private boolean estado = true;

    public Categoria(String nombre, Tipo tipo) {
        this.nombre = nombre;
        this.tipo = tipo;
    }
}

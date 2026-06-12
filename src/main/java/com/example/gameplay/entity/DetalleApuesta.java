package com.example.gameplay.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "detalle_apuestas")
@Getter
@Setter
public class DetalleApuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Muchos detalles pertenecen a una apuesta
    @ManyToOne
    @JoinColumn(name = "apuesta_id", nullable = false)
    private Apuesta apuesta;

    // Cada detalle apunta a una seleccion
    @ManyToOne
    @JoinColumn(name = "seleccion_id", nullable = false)
    private Seleccion seleccion;

    // Momio congelado al momento de apostar (clave: no cambia despues)
    @Column(name = "momio_capturado", nullable = false, precision = 6, scale = 2)
    private BigDecimal momioCapturado;
}
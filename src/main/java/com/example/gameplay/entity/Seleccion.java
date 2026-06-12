package com.example.gameplay.entity;

import com.example.gameplay.enums.EstadoSeleccion;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "selecciones")
@Getter
@Setter
public class Seleccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Muchas selecciones pertenecen a un mercado
    @ManyToOne
    @JoinColumn(name = "mercado_id", nullable = false)
    private Mercado mercado;

    @Column(nullable = false, length = 100)
    private String nombre; // 'Local', 'Empate', 'Visitante', 'Mas de 2.5'

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal momio; // formato decimal (1.95, 2.20)

    // Bloqueo optimista al mover momios (RNF-05)
    @Version
    private Long version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private EstadoSeleccion estado = EstadoSeleccion.PENDIENTE;
}
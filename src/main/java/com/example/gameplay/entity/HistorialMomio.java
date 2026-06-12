package com.example.gameplay.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "historial_momios")
@Getter
@Setter
public class HistorialMomio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Muchos registros de historial pertenecen a una seleccion
    @ManyToOne
    @JoinColumn(name = "seleccion_id", nullable = false)
    private Seleccion seleccion;

    @Column(name = "momio_anterior", nullable = false, precision = 6, scale = 2)
    private BigDecimal momioAnterior;

    @Column(name = "momio_nuevo", nullable = false, precision = 6, scale = 2)
    private BigDecimal momioNuevo;

    @Column(name = "fecha_cambio", nullable = false)
    private LocalDateTime fechaCambio;

    @PrePersist
    protected void alCrear() {
        this.fechaCambio = LocalDateTime.now();
    }
}
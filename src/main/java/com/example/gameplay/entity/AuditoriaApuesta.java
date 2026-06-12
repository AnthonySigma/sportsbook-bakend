package com.example.gameplay.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria_apuestas")
@Getter
@Setter
public class AuditoriaApuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "apuesta_id", nullable = false)
    private Apuesta apuesta;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "fecha_accion", nullable = false)
    private LocalDateTime fechaAccion;

    @Column(name = "momio_original", nullable = false, precision = 10, scale = 2)
    private BigDecimal momioOriginal;

    @Column(name = "saldo_antes", nullable = false, precision = 12, scale = 2)
    private BigDecimal saldoAntes;

    @Column(name = "saldo_despues", nullable = false, precision = 12, scale = 2)
    private BigDecimal saldoDespues;

    @Column(name = "ip_origen", length = 45)
    private String ipOrigen; // soporta IPv4 e IPv6

    @PrePersist
    protected void alCrear() {
        this.fechaAccion = LocalDateTime.now();
    }
}
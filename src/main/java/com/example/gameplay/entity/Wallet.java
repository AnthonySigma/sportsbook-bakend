package com.example.gameplay.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "wallets")
@Getter
@Setter
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relacion 1:1 con Usuario. Cada billetera pertenece a un usuario.
    @OneToOne
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @Column(name = "saldo_disponible", nullable = false, precision = 12, scale = 2)
    private BigDecimal saldoDisponible = BigDecimal.ZERO;

    @Column(name = "saldo_retenido", nullable = false, precision = 12, scale = 2)
    private BigDecimal saldoRetenido = BigDecimal.ZERO;

    // Activa el bloqueo optimista (RNF-05). Hibernate gestiona este campo solo.
    @Version
    private Long version;

    @Column(name = "actualizado_en")
    private LocalDateTime actualizadoEn;

    // Una billetera tiene muchas transacciones
    @OneToMany(mappedBy = "wallet", cascade = CascadeType.ALL)
    private List<Transaccion> transacciones = new ArrayList<>();

    @PrePersist
    @PreUpdate
    protected void alActualizar() {
        this.actualizadoEn = LocalDateTime.now();
    }
}
package com.example.gameplay.entity;

import com.example.gameplay.enums.EstadoApuesta;
import com.example.gameplay.enums.TipoApuesta;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "apuestas")
@Getter
@Setter
public class Apuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Muchas apuestas pertenecen a un usuario
    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "monto_arriesgado", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoArriesgado; // el "stake"

    @Column(name = "momio_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal momioTotal; // producto de momios en un Parlay

    @Column(name = "ganancia_potencial", nullable = false, precision = 12, scale = 2)
    private BigDecimal gananciaPotencial;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoApuesta tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EstadoApuesta estado = EstadoApuesta.ACTIVA;

    @Column(name = "fecha_colocacion", nullable = false, updatable = false)
    private LocalDateTime fechaColocacion;

    @Column(name = "fecha_resolucion")
    private LocalDateTime fechaResolucion;

    // Una apuesta se compone de uno o varios detalles (lineas)
    @OneToMany(mappedBy = "apuesta", cascade = CascadeType.ALL)
    private List<DetalleApuesta> detalles = new ArrayList<>();

    @PrePersist
    protected void alCrear() {
        this.fechaColocacion = LocalDateTime.now();
    }
}
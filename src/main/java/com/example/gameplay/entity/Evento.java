package com.example.gameplay.entity;

import com.example.gameplay.enums.EstadoEvento;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "eventos")
@Getter
@Setter
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Muchos eventos pertenecen a un deporte
    @ManyToOne
    @JoinColumn(name = "deporte_id", nullable = false)
    private Deporte deporte;

    @Column(length = 100)
    private String liga;

    @Column(name = "equipo_local", nullable = false, length = 100)
    private String equipoLocal;

    @Column(name = "equipo_visitante", nullable = false, length = 100)
    private String equipoVisitante;

    @Column(name = "fecha_evento", nullable = false)
    private LocalDateTime fechaEvento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private EstadoEvento estado = EstadoEvento.PROXIMO;

    @Column(name = "resultado_final", length = 50)
    private String resultadoFinal;

    // Un evento ofrece muchos mercados
    @OneToMany(mappedBy = "evento", cascade = CascadeType.ALL)
    private List<Mercado> mercados = new ArrayList<>();
}
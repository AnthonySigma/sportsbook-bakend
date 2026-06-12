package com.example.gameplay.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "mercados")
@Getter
@Setter
public class Mercado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Muchos mercados pertenecen a un evento
    @ManyToOne
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;

    @Column(nullable = false, length = 100)
    private String nombre; // 'Ganador (1X2)', 'Total de goles +/- 2.5'

    @Column(nullable = false)
    private boolean activo = true;

    // Un mercado contiene muchas selecciones
    @OneToMany(mappedBy = "mercado", cascade = CascadeType.ALL)
    private List<Seleccion> selecciones = new ArrayList<>();
}
package com.example.gameplay.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "deportes")
@Getter
@Setter
public class Deporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 50)
    private String nombre; // 'Futbol', 'Basquetbol', 'Boxeo'

    @Column(nullable = false)
    private boolean activo = true;
}
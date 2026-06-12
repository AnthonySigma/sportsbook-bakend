package com.example.gameplay.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "configuracion")
@Getter
@Setter
public class Configuracion {

    // La llave primaria es la clave (texto), no autoincremental
    @Id
    @Column(length = 50)
    private String clave; // 'apuesta_minima', 'apuesta_maxima', etc.

    @Column(nullable = false, length = 100)
    private String valor;

    @Column(length = 255)
    private String descripcion;
}
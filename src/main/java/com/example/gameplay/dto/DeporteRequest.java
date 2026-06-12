package com.example.gameplay.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeporteRequest {

    @NotBlank(message = "El nombre del deporte es obligatorio")
    private String nombre;
}
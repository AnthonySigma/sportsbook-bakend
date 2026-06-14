package com.example.gameplay.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ResolverEventoRequest {

    @NotBlank(message = "El resultado final es obligatorio")
    private String resultadoFinal; // ej. "108-102"

    // Ids de las selecciones ganadoras. Las demas del evento se marcan perdedoras.
    @NotNull(message = "Debe indicar las selecciones ganadoras (puede ser lista vacia)")
    private List<Long> seleccionesGanadoras;
}
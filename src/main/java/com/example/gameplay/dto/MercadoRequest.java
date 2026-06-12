package com.example.gameplay.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class MercadoRequest {

    @NotNull(message = "El evento es obligatorio")
    private Long eventoId;

    @NotBlank(message = "El nombre del mercado es obligatorio")
    private String nombre; // 'Ganador del Partido (1X2)'

    // La lista de selecciones. @Valid hace que tambien se validen por dentro.
    @NotEmpty(message = "Debe incluir al menos una seleccion")
    @Valid
    private List<SeleccionRequest> selecciones;
}
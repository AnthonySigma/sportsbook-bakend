package com.example.gameplay.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class EventoRequest {

    @NotNull(message = "El deporte es obligatorio")
    private Integer deporteId; // el id del deporte (ej. 1 = Futbol)

    private String liga; // opcional

    @NotBlank(message = "El equipo local es obligatorio")
    private String equipoLocal;

    @NotBlank(message = "El equipo visitante es obligatorio")
    private String equipoVisitante;

    @NotNull(message = "La fecha del evento es obligatoria")
    @Future(message = "La fecha del evento debe ser en el futuro")
    private LocalDateTime fechaEvento;
}
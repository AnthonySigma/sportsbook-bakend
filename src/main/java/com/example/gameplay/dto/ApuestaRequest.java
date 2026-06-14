package com.example.gameplay.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class ApuestaRequest {

    @NotNull(message = "El monto es obligatorio")
    @Positive(message = "El monto debe ser mayor que cero")
    private BigDecimal monto;

    // Los ids de las selecciones del cupon (una = simple, varias = parlay)
    @NotEmpty(message = "Debe incluir al menos una seleccion")
    private List<Long> seleccionIds;
}
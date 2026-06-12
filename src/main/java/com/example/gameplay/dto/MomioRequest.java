package com.example.gameplay.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MomioRequest {

    @NotNull(message = "El momio es obligatorio")
    @DecimalMin(value = "1.01", message = "El momio debe ser al menos 1.01")
    private BigDecimal momio;
}
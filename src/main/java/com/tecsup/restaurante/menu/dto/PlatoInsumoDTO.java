package com.tecsup.restaurante.menu.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlatoInsumoDTO {

    private Long idPlatoInsumo;

    @NotNull(message = "El ID del insumo es obligatorio")
    private Long idInsumo;

    private String nombreInsumo;

    private String unidadMedida;

    @NotNull(message = "La cantidad usada es obligatoria")
    @DecimalMin(value = "0.01", message = "La cantidad debe ser mayor a 0")
    private BigDecimal cantidadUsada;
}
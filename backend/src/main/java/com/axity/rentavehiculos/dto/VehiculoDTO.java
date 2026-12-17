package com.axity.rentavehiculos.dto;

import com.axity.rentavehiculos.entity.EstadoVehiculo;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record VehiculoDTO(
    Long id,
    @NotBlank(message = "Placa obligatoria") String placa,
    @NotBlank(message = "Marca obligatoria") String marca,
    @NotBlank(message = "Modelo obligatorio") String modelo,
    @NotNull @Min(1990) @Max(2030) Integer anio,
    @NotBlank(message = "Color obligatorio") String color,
    @NotNull @Positive(message = "Tarifa mayor a 0") BigDecimal tarifaDiaria,
    EstadoVehiculo estado,
    @NotNull(message = "Categoría obligatoria") Long categoriaId,
    String categoriaNombre
) {}

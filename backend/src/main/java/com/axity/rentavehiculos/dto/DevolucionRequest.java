package com.axity.rentavehiculos.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record DevolucionRequest(
    @NotNull LocalDate fechaDevolucionReal,
    @NotNull Boolean tieneFallaMecanica,
    String observacionesDevolucion
) {}

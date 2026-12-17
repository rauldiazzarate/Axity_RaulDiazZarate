package com.axity.rentavehiculos.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank(message = "El número de empleado es obligatorio") String numeroEmpleado,
    @NotBlank(message = "La contraseña es requerida") String password
) {}

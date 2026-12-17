package com.axity.rentavehiculos.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ClienteDTO(
    Long id,
    @NotBlank(message = "Nombre obligatorio") String nombreCompleto,
    @NotBlank(message = "Dirección obligatoria") String direccion,
    @NotNull(message = "Fecha de nacimiento obligatoria") @Past LocalDate fechaNacimiento,
    @NotBlank @Pattern(regexp = "^[0-9]{10,15}$", message = "Teléfono de 10 a 15 dígitos") String numeroTelefono
) {}

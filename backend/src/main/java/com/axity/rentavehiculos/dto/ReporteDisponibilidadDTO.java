package com.axity.rentavehiculos.dto;

import java.util.List;

public record ReporteDisponibilidadDTO(
    long totalFlotilla,
    long disponibles,
    long rentados,
    long conFallaMecanica,
    List<VehiculoDTO> vehiculosDisponibles
) {}

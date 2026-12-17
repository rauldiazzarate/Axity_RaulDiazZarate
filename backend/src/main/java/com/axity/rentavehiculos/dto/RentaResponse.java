package com.axity.rentavehiculos.dto;

import com.axity.rentavehiculos.entity.EstadoRenta;
import java.math.BigDecimal;
import java.time.LocalDate;

public record RentaResponse(
    Long id,
    String clienteNombre,
    String vehiculoPlaca,
    String vehiculoDescripcion,
    String empleadoNumero,
    LocalDate fechaInicio,
    LocalDate fechaFinEstimada,
    LocalDate fechaDevolucionReal,
    BigDecimal montoTotal,
    EstadoRenta estadoRenta,
    String observacionesDevolucion
) {}

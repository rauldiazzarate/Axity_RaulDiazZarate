package com.axity.rentavehiculos.dto;

public record LoginResponse(String token, String numeroEmpleado, String nombreCompleto, String rol) {}

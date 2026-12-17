package com.axity.rentavehiculos.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "categorias_vehiculo")
public class CategoriaVehiculo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 50)
    private String nombre;
    @Column(length = 255)
    private String descripcion;
    @Column(name = "tarifa_base_diaria", nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifaBaseDiaria;

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getTarifaBaseDiaria() { return tarifaBaseDiaria; }
}

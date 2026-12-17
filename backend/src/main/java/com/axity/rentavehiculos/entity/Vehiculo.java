package com.axity.rentavehiculos.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "vehiculos")
public class Vehiculo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 20)
    private String placa;
    @Column(nullable = false, length = 60)
    private String marca;
    @Column(nullable = false, length = 60)
    private String modelo;
    @Column(nullable = false)
    private Integer anio;
    @Column(nullable = false, length = 30)
    private String color;
    @Column(name = "tarifa_diaria", nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifaDiaria;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private EstadoVehiculo estado = EstadoVehiculo.DISPONIBLE;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id", nullable = false)
    private CategoriaVehiculo categoria;

    public boolean estaDisponible() { return this.estado == EstadoVehiculo.DISPONIBLE; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public Integer getAnio() { return anio; }
    public void setAnio(Integer anio) { this.anio = anio; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public BigDecimal getTarifaDiaria() { return tarifaDiaria; }
    public void setTarifaDiaria(BigDecimal tarifaDiaria) { this.tarifaDiaria = tarifaDiaria; }
    public EstadoVehiculo getEstado() { return estado; }
    public void setEstado(EstadoVehiculo estado) { this.estado = estado; }
    public CategoriaVehiculo getCategoria() { return categoria; }
    public void setCategoria(CategoriaVehiculo categoria) { this.categoria = categoria; }
}

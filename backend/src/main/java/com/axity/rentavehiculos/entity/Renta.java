package com.axity.rentavehiculos.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "rentas")
public class Renta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "vehiculo_id", nullable = false)
    private Vehiculo vehiculo;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "empleado_id", nullable = false)
    private Empleado empleado;
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;
    @Column(name = "fecha_fin_estimada", nullable = false)
    private LocalDate fechaFinEstimada;
    @Column(name = "fecha_devolucion_real")
    private LocalDate fechaDevolucionReal;
    @Column(name = "tarifa_diaria_aplicada", nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifaDiariaAplicada;
    @Column(name = "monto_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoTotal;
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_renta", nullable = false, length = 20)
    private EstadoRenta estadoRenta = EstadoRenta.ACTIVA;
    @Column(name = "observaciones_devolucion", length = 300)
    private String observacionesDevolucion;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Vehiculo getVehiculo() { return vehiculo; }
    public void setVehiculo(Vehiculo vehiculo) { this.vehiculo = vehiculo; }
    public Empleado getEmpleado() { return empleado; }
    public void setEmpleado(Empleado empleado) { this.empleado = empleado; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaFinEstimada() { return fechaFinEstimada; }
    public void setFechaFinEstimada(LocalDate fechaFinEstimada) { this.fechaFinEstimada = fechaFinEstimada; }
    public LocalDate getFechaDevolucionReal() { return fechaDevolucionReal; }
    public void setFechaDevolucionReal(LocalDate fechaDevolucionReal) { this.fechaDevolucionReal = fechaDevolucionReal; }
    public BigDecimal getTarifaDiariaAplicada() { return tarifaDiariaAplicada; }
    public void setTarifaDiariaAplicada(BigDecimal tarifaDiariaAplicada) { this.tarifaDiariaAplicada = tarifaDiariaAplicada; }
    public BigDecimal getMontoTotal() { return montoTotal; }
    public void setMontoTotal(BigDecimal montoTotal) { this.montoTotal = montoTotal; }
    public EstadoRenta getEstadoRenta() { return estadoRenta; }
    public void setEstadoRenta(EstadoRenta estadoRenta) { this.estadoRenta = estadoRenta; }
    public String getObservacionesDevolucion() { return observacionesDevolucion; }
    public void setObservacionesDevolucion(String observacionesDevolucion) { this.observacionesDevolucion = observacionesDevolucion; }
}

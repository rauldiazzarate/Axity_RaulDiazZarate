package com.axity.rentavehiculos.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "empleados")
public class Empleado {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "numero_empleado", nullable = false, unique = true, length = 30)
    private String numeroEmpleado;
    @Column(name = "nombre_completo", nullable = false, length = 150)
    private String nombreCompleto;
    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;
    @Column(name = "numero_telefono", nullable = false, length = 20)
    private String numeroTelefono;
    @JsonIgnore @Column(nullable = false)
    private String password;
    @Column(nullable = false, length = 20)
    private String rol = "EMPLOYEE";
    @Column(nullable = false)
    private Boolean activo = true;

    public Long getId() { return id; }
    public String getNumeroEmpleado() { return numeroEmpleado; }
    public void setNumeroEmpleado(String numeroEmpleado) { this.numeroEmpleado = numeroEmpleado; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public String getNumeroTelefono() { return numeroTelefono; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRol() { return rol; }
    public Boolean getActivo() { return activo; }
}

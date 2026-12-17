package com.axity.rentavehiculos.repository;

import com.axity.rentavehiculos.entity.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {
    Optional<Empleado> findByNumeroEmpleadoAndActivoTrue(String numeroEmpleado);
}

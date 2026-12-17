package com.axity.rentavehiculos.repository;

import com.axity.rentavehiculos.entity.EstadoVehiculo;
import com.axity.rentavehiculos.entity.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {
    List<Vehiculo> findByEstado(EstadoVehiculo estado);
    List<Vehiculo> findByEstadoAndCategoriaId(EstadoVehiculo estado, Long categoriaId);
    long countByEstado(EstadoVehiculo estado);
    boolean existsByPlacaIgnoreCase(String placa);
}

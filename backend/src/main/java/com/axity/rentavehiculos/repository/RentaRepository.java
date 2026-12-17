package com.axity.rentavehiculos.repository;

import com.axity.rentavehiculos.entity.EstadoRenta;
import com.axity.rentavehiculos.entity.Renta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RentaRepository extends JpaRepository<Renta, Long> {
    List<Renta> findByEstadoRentaOrderByFechaInicioDesc(EstadoRenta estadoRenta);
    List<Renta> findAllByOrderByIdDesc();
}

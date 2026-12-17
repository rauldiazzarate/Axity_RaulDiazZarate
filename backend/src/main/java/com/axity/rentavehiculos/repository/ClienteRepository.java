package com.axity.rentavehiculos.repository;

import com.axity.rentavehiculos.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {}

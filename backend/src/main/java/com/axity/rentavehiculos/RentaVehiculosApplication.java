package com.axity.rentavehiculos;

import com.axity.rentavehiculos.repository.EmpleadoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class RentaVehiculosApplication {
    public static void main(String[] args) {
        SpringApplication.run(RentaVehiculosApplication.class, args);
    }

    @Bean
    CommandLineRunner initSeedPasswords(EmpleadoRepository empleadoRepository, PasswordEncoder encoder) {
        return args -> empleadoRepository.findAll().forEach(emp -> {
            if (!encoder.matches("Admin123*", emp.getPassword())) {
                emp.setPassword(encoder.encode("Admin123*"));
                empleadoRepository.save(emp);
            }
        });
    }
}

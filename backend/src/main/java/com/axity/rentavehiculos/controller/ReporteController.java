package com.axity.rentavehiculos.controller;

import com.axity.rentavehiculos.dto.RentaResponse;
import com.axity.rentavehiculos.dto.ReporteDisponibilidadDTO;
import com.axity.rentavehiculos.service.RentaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {
    private final RentaService rentaService;

    public ReporteController(RentaService rentaService) {
        this.rentaService = rentaService;
    }

    @GetMapping("/rentas-activas")
    public List<RentaResponse> activas() {
        return rentaService.listarActivas();
    }

    @GetMapping("/rentas-realizadas")
    public List<RentaResponse> realizadas() {
        return rentaService.listarRealizadas();
    }

    @GetMapping("/disponibilidad")
    public ReporteDisponibilidadDTO disponibilidad() {
        return rentaService.obtenerDisponibilidad();
    }
}

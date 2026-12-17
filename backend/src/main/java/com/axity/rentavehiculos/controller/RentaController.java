package com.axity.rentavehiculos.controller;

import com.axity.rentavehiculos.dto.DevolucionRequest;
import com.axity.rentavehiculos.dto.RentaRequest;
import com.axity.rentavehiculos.dto.RentaResponse;
import com.axity.rentavehiculos.service.RentaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rentas")
public class RentaController {
    private final RentaService rentaService;

    public RentaController(RentaService rentaService) {
        this.rentaService = rentaService;
    }

    @PostMapping
    public ResponseEntity<RentaResponse> crear(@Valid @RequestBody RentaRequest dto, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(rentaService.registrarRenta(dto, auth.getName()));
    }

    @PostMapping("/{id}/devolucion")
    public RentaResponse devolver(@PathVariable Long id, @Valid @RequestBody DevolucionRequest dto) {
        return rentaService.registrarDevolucion(id, dto);
    }
}

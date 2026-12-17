package com.axity.rentavehiculos.controller;

import com.axity.rentavehiculos.dto.VehiculoDTO;
import com.axity.rentavehiculos.entity.CategoriaVehiculo;
import com.axity.rentavehiculos.entity.EstadoVehiculo;
import com.axity.rentavehiculos.service.VehiculoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehiculos")
public class VehiculoController {
    private final VehiculoService vehiculoService;

    public VehiculoController(VehiculoService vehiculoService) {
        this.vehiculoService = vehiculoService;
    }

    @GetMapping
    public List<VehiculoDTO> listar() {
        return vehiculoService.listar();
    }

    @GetMapping("/disponibles")
    public List<VehiculoDTO> disponibles(@RequestParam(required = false) Long categoriaId) {
        return vehiculoService.listarDisponibles(categoriaId);
    }

    @GetMapping("/categorias")
    public List<CategoriaVehiculo> categorias() {
        return vehiculoService.listarCategorias();
    }

    @PostMapping
    public ResponseEntity<VehiculoDTO> registrar(@Valid @RequestBody VehiculoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculoService.registrar(dto));
    }

    @PatchMapping("/{id}/estado")
    public VehiculoDTO cambiarEstado(@PathVariable Long id, @RequestParam EstadoVehiculo estado) {
        return vehiculoService.cambiarEstado(id, estado);
    }
}

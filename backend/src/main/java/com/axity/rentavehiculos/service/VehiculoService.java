package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.VehiculoDTO;
import com.axity.rentavehiculos.entity.CategoriaVehiculo;
import com.axity.rentavehiculos.entity.EstadoVehiculo;
import com.axity.rentavehiculos.entity.Vehiculo;
import com.axity.rentavehiculos.exception.NegocioException;
import com.axity.rentavehiculos.repository.CategoriaVehiculoRepository;
import com.axity.rentavehiculos.repository.VehiculoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VehiculoService {
    private final VehiculoRepository vehiculoRepository;
    private final CategoriaVehiculoRepository categoriaRepository;

    public VehiculoService(VehiculoRepository vehiculoRepository,
                           CategoriaVehiculoRepository categoriaRepository) {
        this.vehiculoRepository = vehiculoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<VehiculoDTO> listar() {
        return vehiculoRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<VehiculoDTO> listarDisponibles(Long categoriaId) {
        List<Vehiculo> lista = categoriaId != null
                ? vehiculoRepository.findByEstadoAndCategoriaId(EstadoVehiculo.DISPONIBLE, categoriaId)
                : vehiculoRepository.findByEstado(EstadoVehiculo.DISPONIBLE);
        return lista.stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<CategoriaVehiculo> listarCategorias() {
        return categoriaRepository.findAll();
    }

    @Transactional
    public VehiculoDTO registrar(VehiculoDTO dto) {
        String placa = dto.placa().trim().toUpperCase();
        if (vehiculoRepository.existsByPlacaIgnoreCase(placa)) {
            throw new NegocioException("Ya existe un vehículo con la placa " + placa);
        }
        CategoriaVehiculo cat = categoriaRepository.findById(dto.categoriaId())
                .orElseThrow(() -> new EntityNotFoundException("Categoría no encontrada"));

        Vehiculo v = new Vehiculo();
        v.setPlaca(placa);
        v.setMarca(dto.marca().trim());
        v.setModelo(dto.modelo().trim());
        v.setAnio(dto.anio());
        v.setColor(dto.color().trim());
        v.setTarifaDiaria(dto.tarifaDiaria());
        v.setEstado(EstadoVehiculo.DISPONIBLE);
        v.setCategoria(cat);
        return toDTO(vehiculoRepository.save(v));
    }

    @Transactional
    public VehiculoDTO cambiarEstado(Long id, EstadoVehiculo nuevoEstado) {
        Vehiculo v = vehiculoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Vehículo no encontrado"));
        if (v.getEstado() == EstadoVehiculo.RENTADO) {
            throw new NegocioException("No se puede cambiar el estado de un vehículo rentado.");
        }
        if (nuevoEstado == EstadoVehiculo.RENTADO) {
            throw new NegocioException("El estado RENTADO solo se asigna al registrar una renta.");
        }
        v.setEstado(nuevoEstado);
        return toDTO(vehiculoRepository.save(v));
    }

    public VehiculoDTO toDTO(Vehiculo v) {
        return new VehiculoDTO(v.getId(), v.getPlaca(), v.getMarca(), v.getModelo(),
                v.getAnio(), v.getColor(), v.getTarifaDiaria(), v.getEstado(),
                v.getCategoria().getId(), v.getCategoria().getNombre());
    }
}

package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.*;
import com.axity.rentavehiculos.entity.*;
import com.axity.rentavehiculos.exception.NegocioException;
import com.axity.rentavehiculos.repository.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class RentaService {
    private final RentaRepository rentaRepository;
    private final VehiculoRepository vehiculoRepository;
    private final ClienteRepository clienteRepository;
    private final EmpleadoRepository empleadoRepository;
    private final VehiculoService vehiculoService;

    public RentaService(RentaRepository rentaRepository,
                        VehiculoRepository vehiculoRepository,
                        ClienteRepository clienteRepository,
                        EmpleadoRepository empleadoRepository,
                        VehiculoService vehiculoService) {
        this.rentaRepository = rentaRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.clienteRepository = clienteRepository;
        this.empleadoRepository = empleadoRepository;
        this.vehiculoService = vehiculoService;
    }

    @Transactional
    public RentaResponse registrarRenta(RentaRequest dto, String numeroEmpleado) {
        if (!dto.fechaFinEstimada().isAfter(dto.fechaInicio())) {
            throw new NegocioException("La fecha de fin debe ser posterior a la de inicio.");
        }
        Cliente cliente = clienteRepository.findById(dto.clienteId())
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado"));
        Vehiculo vehiculo = vehiculoRepository.findById(dto.vehiculoId())
                .orElseThrow(() -> new EntityNotFoundException("Vehículo no encontrado"));
        Empleado empleado = empleadoRepository.findByNumeroEmpleadoAndActivoTrue(numeroEmpleado)
                .orElseThrow(() -> new EntityNotFoundException("Empleado no encontrado"));

        if (!vehiculo.estaDisponible()) {
            throw new NegocioException("Vehículo no disponible. Estado actual: " + vehiculo.getEstado());
        }

        long dias = ChronoUnit.DAYS.between(dto.fechaInicio(), dto.fechaFinEstimada());
        BigDecimal total = vehiculo.getTarifaDiaria().multiply(BigDecimal.valueOf(dias));

        vehiculo.setEstado(EstadoVehiculo.RENTADO);
        vehiculoRepository.save(vehiculo);

        Renta r = new Renta();
        r.setCliente(cliente);
        r.setVehiculo(vehiculo);
        r.setEmpleado(empleado);
        r.setFechaInicio(dto.fechaInicio());
        r.setFechaFinEstimada(dto.fechaFinEstimada());
        r.setTarifaDiariaAplicada(vehiculo.getTarifaDiaria());
        r.setMontoTotal(total);
        r.setEstadoRenta(EstadoRenta.ACTIVA);
        return toDTO(rentaRepository.save(r));
    }

    @Transactional
    public RentaResponse registrarDevolucion(Long rentaId, DevolucionRequest dto) {
        Renta r = rentaRepository.findById(rentaId)
                .orElseThrow(() -> new EntityNotFoundException("Renta no encontrada"));
        if (r.getEstadoRenta() != EstadoRenta.ACTIVA) {
            throw new NegocioException("Solo se pueden devolver rentas activas.");
        }
        if (dto.fechaDevolucionReal().isBefore(r.getFechaInicio())) {
            throw new NegocioException("La devolución no puede ser anterior al inicio.");
        }

        long dias = Math.max(1, ChronoUnit.DAYS.between(r.getFechaInicio(), dto.fechaDevolucionReal()));
        r.setFechaDevolucionReal(dto.fechaDevolucionReal());
        r.setMontoTotal(r.getTarifaDiariaAplicada().multiply(BigDecimal.valueOf(dias)));
        r.setEstadoRenta(EstadoRenta.FINALIZADA);
        r.setObservacionesDevolucion(dto.observacionesDevolucion());

        Vehiculo v = r.getVehiculo();
        v.setEstado(Boolean.TRUE.equals(dto.tieneFallaMecanica())
                ? EstadoVehiculo.FALLA_MECANICA
                : EstadoVehiculo.DISPONIBLE);
        vehiculoRepository.save(v);

        return toDTO(rentaRepository.save(r));
    }

    @Transactional(readOnly = true)
    public List<RentaResponse> listarActivas() {
        return rentaRepository.findByEstadoRentaOrderByFechaInicioDesc(EstadoRenta.ACTIVA)
                .stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<RentaResponse> listarRealizadas() {
        return rentaRepository.findAllByOrderByIdDesc().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public ReporteDisponibilidadDTO obtenerDisponibilidad() {
        List<VehiculoDTO> disponibles = vehiculoRepository.findByEstado(EstadoVehiculo.DISPONIBLE)
                .stream().map(vehiculoService::toDTO).toList();
        return new ReporteDisponibilidadDTO(
                vehiculoRepository.count(),
                vehiculoRepository.countByEstado(EstadoVehiculo.DISPONIBLE),
                vehiculoRepository.countByEstado(EstadoVehiculo.RENTADO),
                vehiculoRepository.countByEstado(EstadoVehiculo.FALLA_MECANICA),
                disponibles
        );
    }

    private RentaResponse toDTO(Renta r) {
        return new RentaResponse(
                r.getId(),
                r.getCliente().getNombreCompleto(),
                r.getVehiculo().getPlaca(),
                r.getVehiculo().getMarca() + " " + r.getVehiculo().getModelo(),
                r.getEmpleado().getNumeroEmpleado(),
                r.getFechaInicio(),
                r.getFechaFinEstimada(),
                r.getFechaDevolucionReal(),
                r.getMontoTotal(),
                r.getEstadoRenta(),
                r.getObservacionesDevolucion()
        );
    }
}

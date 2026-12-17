package com.axity.rentavehiculos;

import com.axity.rentavehiculos.dto.DevolucionRequest;
import com.axity.rentavehiculos.dto.RentaRequest;
import com.axity.rentavehiculos.dto.RentaResponse;
import com.axity.rentavehiculos.entity.*;
import com.axity.rentavehiculos.exception.NegocioException;
import com.axity.rentavehiculos.repository.*;
import com.axity.rentavehiculos.service.RentaService;
import com.axity.rentavehiculos.service.VehiculoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentaServiceTest {
    @Mock private RentaRepository rentaRepository;
    @Mock private VehiculoRepository vehiculoRepository;
    @Mock private ClienteRepository clienteRepository;
    @Mock private EmpleadoRepository empleadoRepository;
    @Mock private VehiculoService vehiculoService;

    @InjectMocks private RentaService rentaService;

    private Cliente cliente;
    private Vehiculo vehiculo;
    private Empleado empleado;

    @BeforeEach
    void setUp() {
        cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNombreCompleto("Ana Ramírez");

        vehiculo = new Vehiculo();
        vehiculo.setId(1L);
        vehiculo.setPlaca("ABC-101-A");
        vehiculo.setMarca("Nissan");
        vehiculo.setModelo("March");
        vehiculo.setTarifaDiaria(new BigDecimal("550.00"));
        vehiculo.setEstado(EstadoVehiculo.DISPONIBLE);

        empleado = new Empleado();
        empleado.setNumeroEmpleado("EMP-001");
    }

    @Test
    void registrarRenta_Disponible_CambiaARentado() {
        RentaRequest req = new RentaRequest(1L, 1L, LocalDate.now(), LocalDate.now().plusDays(3));
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(vehiculoRepository.findById(1L)).thenReturn(Optional.of(vehiculo));
        when(empleadoRepository.findByNumeroEmpleadoAndActivoTrue("EMP-001")).thenReturn(Optional.of(empleado));
        when(rentaRepository.save(any(Renta.class))).thenAnswer(i -> i.getArgument(0));

        RentaResponse res = rentaService.registrarRenta(req, "EMP-001");

        assertEquals(EstadoRenta.ACTIVA, res.estadoRenta());
        assertEquals(new BigDecimal("1650.00"), res.montoTotal());
        assertEquals(EstadoVehiculo.RENTADO, vehiculo.getEstado());
    }

    @Test
    void registrarRenta_ConFallaMecanica_LanzaExcepcion() {
        vehiculo.setEstado(EstadoVehiculo.FALLA_MECANICA);
        RentaRequest req = new RentaRequest(1L, 1L, LocalDate.now(), LocalDate.now().plusDays(2));
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(vehiculoRepository.findById(1L)).thenReturn(Optional.of(vehiculo));
        when(empleadoRepository.findByNumeroEmpleadoAndActivoTrue("EMP-001")).thenReturn(Optional.of(empleado));

        assertThrows(NegocioException.class, () -> rentaService.registrarRenta(req, "EMP-001"));
        verify(rentaRepository, never()).save(any());
    }

    @Test
    void registrarRenta_FechasInvalidas_LanzaExcepcion() {
        RentaRequest req = new RentaRequest(1L, 1L, LocalDate.now(), LocalDate.now());
        assertThrows(NegocioException.class, () -> rentaService.registrarRenta(req, "EMP-001"));
    }

    @Test
    void devolver_ConFallaMecanica_BloqueaVehiculo() {
        vehiculo.setEstado(EstadoVehiculo.RENTADO);
        Renta activa = new Renta();
        activa.setCliente(cliente);
        activa.setVehiculo(vehiculo);
        activa.setEmpleado(empleado);
        activa.setFechaInicio(LocalDate.now().minusDays(2));
        activa.setTarifaDiariaAplicada(new BigDecimal("550.00"));
        activa.setEstadoRenta(EstadoRenta.ACTIVA);

        when(rentaRepository.findById(10L)).thenReturn(Optional.of(activa));
        when(rentaRepository.save(any(Renta.class))).thenAnswer(i -> i.getArgument(0));

        RentaResponse res = rentaService.registrarDevolucion(10L,
                new DevolucionRequest(LocalDate.now(), true, "Falla en frenos"));

        assertEquals(EstadoRenta.FINALIZADA, res.estadoRenta());
        assertEquals(EstadoVehiculo.FALLA_MECANICA, vehiculo.getEstado());
        assertEquals(new BigDecimal("1100.00"), res.montoTotal());
    }
}

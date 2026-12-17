package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.ClienteDTO;
import com.axity.rentavehiculos.entity.Cliente;
import com.axity.rentavehiculos.exception.NegocioException;
import com.axity.rentavehiculos.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
public class ClienteService {
    private final ClienteRepository clienteRepository;
    private final int edadMinima;

    public ClienteService(ClienteRepository clienteRepository,
                          @Value("${app.negocio.edad-minima:18}") int edadMinima) {
        this.clienteRepository = clienteRepository;
        this.edadMinima = edadMinima;
    }

    @Transactional(readOnly = true)
    public List<ClienteDTO> listar() {
        return clienteRepository.findAll().stream()
                .map(c -> new ClienteDTO(c.getId(), c.getNombreCompleto(), c.getDireccion(),
                        c.getFechaNacimiento(), c.getNumeroTelefono()))
                .toList();
    }

    @Transactional
    public ClienteDTO crear(ClienteDTO dto) {
        if (Period.between(dto.fechaNacimiento(), LocalDate.now()).getYears() < edadMinima) {
            throw new NegocioException("El cliente debe tener al menos " + edadMinima + " años.");
        }
        Cliente c = new Cliente();
        c.setNombreCompleto(dto.nombreCompleto().trim());
        c.setDireccion(dto.direccion().trim());
        c.setFechaNacimiento(dto.fechaNacimiento());
        c.setNumeroTelefono(dto.numeroTelefono().trim());
        Cliente saved = clienteRepository.save(c);
        return new ClienteDTO(saved.getId(), saved.getNombreCompleto(), saved.getDireccion(),
                saved.getFechaNacimiento(), saved.getNumeroTelefono());
    }
}

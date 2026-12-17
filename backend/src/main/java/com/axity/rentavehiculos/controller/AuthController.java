package com.axity.rentavehiculos.controller;

import com.axity.rentavehiculos.dto.LoginRequest;
import com.axity.rentavehiculos.dto.LoginResponse;
import com.axity.rentavehiculos.entity.Empleado;
import com.axity.rentavehiculos.repository.EmpleadoRepository;
import com.axity.rentavehiculos.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final EmpleadoRepository empleadoRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(EmpleadoRepository empleadoRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.empleadoRepository = empleadoRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        Empleado emp = empleadoRepository.findByNumeroEmpleadoAndActivoTrue(req.numeroEmpleado())
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));
        if (!passwordEncoder.matches(req.password(), emp.getPassword())) {
            throw new BadCredentialsException("Credenciales inválidas");
        }
        String token = jwtUtil.generarToken(emp.getNumeroEmpleado(), emp.getRol());
        return new LoginResponse(token, emp.getNumeroEmpleado(), emp.getNombreCompleto(), emp.getRol());
    }
}

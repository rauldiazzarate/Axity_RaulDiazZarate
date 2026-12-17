-- DML - Datos iniciales de prueba
-- Al arrancar el backend, RentaVehiculosApplication asegura que las contraseñas queden cifradas para "Admin123*"

INSERT INTO empleados (numero_empleado, nombre_completo, fecha_nacimiento, numero_telefono, password, rol, activo)
VALUES
('EMP-001', 'Carlos Mendoza Rivera', '1992-05-14', '5512345678', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'EMPLOYEE', TRUE),
('EMP-002', 'Laura Gómez Torres', '1995-09-22', '5587654321', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'EMPLOYEE', TRUE);

INSERT INTO categorias_vehiculo (nombre, descripcion, tarifa_base_diaria)
VALUES
('Económico', 'Compactos de bajo consumo', 550.00),
('Sedán', 'Vehículos medianos para ciudad o carretera', 850.00),
('SUV', 'Camionetas amplias', 1350.00);

INSERT INTO vehiculos (placa, marca, modelo, anio, color, tarifa_diaria, estado, categoria_id)
VALUES
('ABC-101-A', 'Nissan', 'March', 2023, 'Blanco', 550.00, 'DISPONIBLE', 1),
('DEF-201-B', 'Volkswagen', 'Jetta', 2023, 'Negro', 850.00, 'RENTADO', 2),
('DEF-202-B', 'Toyota', 'Corolla', 2024, 'Plata', 890.00, 'DISPONIBLE', 2),
('GHI-301-C', 'Mazda', 'CX-5', 2023, 'Rojo', 1350.00, 'DISPONIBLE', 3),
('GHI-302-C', 'Honda', 'CR-V', 2022, 'Azul', 1300.00, 'FALLA_MECANICA', 3);

INSERT INTO clientes (nombre_completo, direccion, fecha_nacimiento, numero_telefono)
VALUES
('Ana Sofía Ramírez Cruz', 'Av. Insurgentes Sur 1450, CDMX', '1990-03-18', '5544332211'),
('Jorge Luis Hernández Soto', 'Calle Reforma 230, Edo. de México', '1988-11-05', '5599887766'),
('Mariana Castillo Vega', 'Blvd. Ávila Camacho 88, Naucalpan', '1996-07-30', '5511223344');

INSERT INTO rentas (cliente_id, vehiculo_id, empleado_id, fecha_inicio, fecha_fin_estimada, fecha_devolucion_real, tarifa_diaria_aplicada, monto_total, estado_renta, observaciones_devolucion)
VALUES
(1, 1, 1, CURRENT_DATE - INTERVAL '8 days', CURRENT_DATE - INTERVAL '5 days', CURRENT_DATE - INTERVAL '5 days', 550.00, 1650.00, 'FINALIZADA', 'Devuelto sin detalles'),
(2, 2, 1, CURRENT_DATE - INTERVAL '2 days', CURRENT_DATE + INTERVAL '3 days', NULL, 850.00, 4250.00, 'ACTIVA', NULL);

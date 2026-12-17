-- DDL - Sistema de Renta de Vehículos (PostgreSQL 17)

DROP TABLE IF EXISTS rentas CASCADE;
DROP TABLE IF EXISTS vehiculos CASCADE;
DROP TABLE IF EXISTS categorias_vehiculo CASCADE;
DROP TABLE IF EXISTS clientes CASCADE;
DROP TABLE IF EXISTS empleados CASCADE;

CREATE TABLE empleados (
    id BIGSERIAL PRIMARY KEY,
    numero_empleado VARCHAR(30) NOT NULL UNIQUE,
    nombre_completo VARCHAR(150) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    numero_telefono VARCHAR(20) NOT NULL,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL DEFAULT 'EMPLOYEE',
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_empleado_rol CHECK (rol = 'EMPLOYEE')
);

CREATE TABLE clientes (
    id BIGSERIAL PRIMARY KEY,
    nombre_completo VARCHAR(150) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    numero_telefono VARCHAR(20) NOT NULL,
    fecha_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE categorias_vehiculo (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    tarifa_base_diaria NUMERIC(10, 2) NOT NULL CHECK (tarifa_base_diaria > 0)
);

CREATE TABLE vehiculos (
    id BIGSERIAL PRIMARY KEY,
    placa VARCHAR(20) NOT NULL UNIQUE,
    marca VARCHAR(60) NOT NULL,
    modelo VARCHAR(60) NOT NULL,
    anio INT NOT NULL CHECK (anio >= 1990 AND anio <= 2030),
    color VARCHAR(30) NOT NULL,
    tarifa_diaria NUMERIC(10, 2) NOT NULL CHECK (tarifa_diaria > 0),
    estado VARCHAR(25) NOT NULL DEFAULT 'DISPONIBLE',
    categoria_id BIGINT NOT NULL REFERENCES categorias_vehiculo(id),
    CONSTRAINT chk_vehiculo_estado CHECK (estado IN ('DISPONIBLE', 'RENTADO', 'FALLA_MECANICA'))
);

CREATE TABLE rentas (
    id BIGSERIAL PRIMARY KEY,
    cliente_id BIGINT NOT NULL REFERENCES clientes(id),
    vehiculo_id BIGINT NOT NULL REFERENCES vehiculos(id),
    empleado_id BIGINT NOT NULL REFERENCES empleados(id),
    fecha_inicio DATE NOT NULL,
    fecha_fin_estimada DATE NOT NULL,
    fecha_devolucion_real DATE NULL,
    tarifa_diaria_aplicada NUMERIC(10, 2) NOT NULL CHECK (tarifa_diaria_aplicada > 0),
    monto_total NUMERIC(12, 2) NOT NULL CHECK (monto_total >= 0),
    estado_renta VARCHAR(20) NOT NULL DEFAULT 'ACTIVA',
    observaciones_devolucion VARCHAR(300),
    CONSTRAINT chk_renta_fechas CHECK (fecha_fin_estimada > fecha_inicio),
    CONSTRAINT chk_renta_estado CHECK (estado_renta IN ('ACTIVA', 'FINALIZADA'))
);

CREATE INDEX idx_vehiculos_estado ON vehiculos(estado);
CREATE INDEX idx_rentas_estado ON rentas(estado_renta);

# Documentación Técnica — Sistema de Renta de Vehículos

## 1. Requerimientos

### Funcionales
- **RF-01 Login JWT:** autenticación de empleados con rol único `EMPLOYEE`.
- **RF-02 Clientes:** registro y consulta de nombre completo, dirección, fecha de nacimiento y teléfono.
- **RF-03 Vehículos y categorías:** registro y consulta de flotilla en categorías `Económico`, `Sedán` y `SUV`, con tarifa diaria y estado (`DISPONIBLE`, `RENTADO`, `FALLA_MECANICA`).
- **RF-04 Rentas:** asignación de un vehículo disponible a un cliente durante un periodo de fechas.
- **RF-05 Devoluciones:** cierre de la renta activa y actualización del estado del vehículo (`DISPONIBLE` o `FALLA_MECANICA`).
- **RF-06 Reportes:** rentas activas, rentas realizadas y disponibilidad de vehículos.

### No funcionales
- API REST stateless asegurada con JWT y contraseñas encriptadas con BCrypt.
- Validaciones de entrada con `jakarta.validation` y manejo global de errores.
- PostgreSQL 17 ejecutado localmente en Docker.

## 2. Reglas de negocio

1. Un vehículo en estado `RENTADO` o `FALLA_MECANICA` no puede asignarse a una renta.
2. La fecha de fin estimada debe ser posterior a la fecha de inicio.
3. La fecha de devolución real no puede ser anterior a la fecha de inicio.
4. El cliente debe tener al menos 18 años (configurable en `application.properties`).
5. Si al devolver se reporta falla mecánica, el vehículo pasa a `FALLA_MECANICA` hasta ser habilitado manualmente.
6. No se permite cambiar manualmente el estado de un vehículo `RENTADO`.

## 3. Diagrama Entidad-Relación

```mermaid
erDiagram
    EMPLEADOS ||--o{ RENTAS : registra
    CLIENTES ||--o{ RENTAS : solicita
    CATEGORIAS_VEHICULO ||--o{ VEHICULOS : clasifica
    VEHICULOS ||--o{ RENTAS : asignado_en

    EMPLEADOS {
        bigint id PK
        varchar numero_empleado UK
        varchar nombre_completo
        date fecha_nacimiento
        varchar numero_telefono
        varchar password
        varchar rol
        boolean activo
    }
    CLIENTES {
        bigint id PK
        varchar nombre_completo
        varchar direccion
        date fecha_nacimiento
        varchar numero_telefono
        timestamp fecha_registro
    }
    CATEGORIAS_VEHICULO {
        bigint id PK
        varchar nombre UK
        varchar descripcion
        numeric tarifa_base_diaria
    }
    VEHICULOS {
        bigint id PK
        varchar placa UK
        varchar marca
        varchar modelo
        int anio
        varchar color
        numeric tarifa_diaria
        varchar estado
        bigint categoria_id FK
    }
    RENTAS {
        bigint id PK
        bigint cliente_id FK
        bigint vehiculo_id FK
        bigint empleado_id FK
        date fecha_inicio
        date fecha_fin_estimada
        date fecha_devolucion_real
        numeric tarifa_diaria_aplicada
        numeric monto_total
        varchar estado_renta
        varchar observaciones_devolucion
    }
```

## 4. Flujo de renta (secuencia)

```mermaid
sequenceDiagram
    actor E as Empleado
    participant A as Angular
    participant F as JwtFilter
    participant R as RentaController / RentaService
    participant DB as PostgreSQL 17

    E->>A: Selecciona cliente, vehículo disponible y fechas
    A->>F: POST /api/rentas (Bearer JWT)
    F->>R: Valida token y rol EMPLOYEE
    R->>DB: Valida estado DISPONIBLE
    R->>DB: Cambia vehículo a RENTADO e inserta renta ACTIVA
    DB-->>R: OK
    R-->>A: 201 Created (RentaResponse)
```

## 5. Pseudocódigo principal

### Registrar renta
```text
INICIO registrarRenta(clienteId, vehiculoId, fechaInicio, fechaFin, numeroEmpleado)
    SI fechaFin <= fechaInicio -> LANZAR NegocioException
    cliente <- buscarCliente(clienteId)
    vehiculo <- buscarVehiculo(vehiculoId)
    empleado <- buscarEmpleadoActivo(numeroEmpleado)
    SI vehiculo.estado != DISPONIBLE -> LANZAR NegocioException
    dias <- diasEntre(fechaInicio, fechaFin)
    monto <- dias * vehiculo.tarifaDiaria
    vehiculo.estado <- RENTADO
    guardar(vehiculo)
    RETORNAR guardar(nueva Renta ACTIVA con monto)
FIN
```

### Registrar devolución
```text
INICIO registrarDevolucion(rentaId, fechaDevolucion, tieneFalla, observaciones)
    renta <- buscarRenta(rentaId)
    SI renta.estadoRenta != ACTIVA -> LANZAR NegocioException
    SI fechaDevolucion < renta.fechaInicio -> LANZAR NegocioException
    dias <- MAX(1, diasEntre(renta.fechaInicio, fechaDevolucion))
    renta.montoTotal <- dias * renta.tarifaDiariaAplicada
    renta.fechaDevolucionReal <- fechaDevolucion
    renta.estadoRenta <- FINALIZADA
    renta.observacionesDevolucion <- observaciones
    renta.vehiculo.estado <- SI tieneFalla ENTONCES FALLA_MECANICA SINO DISPONIBLE
    guardar(renta.vehiculo)
    RETORNAR guardar(renta)
FIN
```

## 6. Endpoints REST

Todos requieren `Authorization: Bearer <token>` excepto `/api/auth/login`.

| Método | Ruta | Función |
|--------|------|---------|
| `POST` | `/api/auth/login` | Iniciar sesión y obtener JWT |
| `GET` | `/api/clientes` | Listar clientes |
| `POST` | `/api/clientes` | Registrar cliente |
| `GET` | `/api/vehiculos` | Listar flotilla completa |
| `GET` | `/api/vehiculos/disponibles` | Listar disponibles (`?categoriaId=` opcional) |
| `GET` | `/api/vehiculos/categorias` | Listar categorías |
| `POST` | `/api/vehiculos` | Registrar vehículo |
| `PATCH` | `/api/vehiculos/{id}/estado` | Cambiar estado entre `DISPONIBLE` y `FALLA_MECANICA` |
| `POST` | `/api/rentas` | Registrar renta |
| `POST` | `/api/rentas/{id}/devolucion` | Registrar devolución |
| `GET` | `/api/reportes/rentas-activas` | Reporte de rentas activas |
| `GET` | `/api/reportes/rentas-realizadas` | Reporte de todas las rentas |
| `GET` | `/api/reportes/disponibilidad` | Resumen y lista de vehículos disponibles |

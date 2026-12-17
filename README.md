# Sistema de Renta de Vehículos

Proyecto final de la Academia Java y Python (Axity). Permite administrar clientes, vehículos por categoría, rentas, devoluciones y reportes básicos con autenticación JWT y rol único `EMPLOYEE`.

## Herramientas y versiones

- **Base de datos:** PostgreSQL 17 (Docker Compose)
- **Backend:** Java 21, Maven 3.6.3+, Spring Boot 4.2.0 (Web, Validation, Data JPA, Security, JJWT 0.12.6)
- **Frontend:** Angular 22, Node.js 24 LTS
- **Pruebas:** JUnit 5 y Mockito
- **Control de versiones:** Git

## Explicación general y patrones de diseño

Flujo principal: el empleado inicia sesión con sus credenciales, consulta los vehículos disponibles, registra la renta para un cliente y, al finalizar el periodo, registra la devolución indicando si hubo falla mecánica para liberar o bloquear el vehículo.

Los parámetros generales del negocio (edad mínima del cliente y configuración JWT) están en `backend/src/main/resources/application.properties`.

```text
[Angular] --(HTTP + Bearer JWT)--> [JwtFilter -> Controllers]
                                           |
                                      [Services (@Transactional)]
                                           |
                                    [JpaRepository] --> [PostgreSQL 17]
```

Patrones y prácticas aplicadas:
- **Arquitectura en capas:** `controller`, `service`, `repository`, `entity`, `dto`, `security` y `exception`.
- **Repository:** interfaces `JpaRepository` para acceder a PostgreSQL.
- **DTO:** Java `record` con validaciones (`jakarta.validation`) para entrada y salida de datos.
- **Service / Transacciones:** reglas de negocio encapsuladas con `@Transactional`.
- **Filtro JWT (Chain of Responsibility):** `JwtFilter` valida el token y asigna `ROLE_EMPLOYEE`.
- **Manejo centralizado de errores:** `GlobalExceptionHandler` con `@RestControllerAdvice`.
- **Principios SOLID:** inyección por constructor y responsabilidades separadas por módulo.

## Configuración y ejecución

### 1. Levantar la base de datos (Docker)
En la raíz del proyecto:
```bash
docker compose up -d
```

### 2. Cargar DDL y DML
**Linux / macOS / Git Bash:**
```bash
docker exec -i java-python-final-project psql -U postgres -d postgres < database/ddl.sql
docker exec -i java-python-final-project psql -U postgres -d postgres < database/dml.sql
```
**PowerShell (Windows):**
```powershell
Get-Content database/ddl.sql | docker exec -i java-python-final-project psql -U postgres -d postgres
Get-Content database/dml.sql | docker exec -i java-python-final-project psql -U postgres -d postgres
```

### 3. Ejecutar backend y pruebas
```bash
cd backend
mvn clean test
mvn spring-boot:run
```
API disponible en `http://localhost:8080`.

### 4. Ejecutar frontend
```bash
cd frontend
npm install
npm start
```
Interfaz disponible en `http://localhost:4200`.

## Pasos para probar el aplicativo

1. **Login:** abrir `http://localhost:4200/login` e ingresar con:
   - Empleado: `EMP-001` | Contraseña: `Admin123*`
   - (También existe `EMP-002` | Contraseña: `Admin123*`)
2. **Clientes:** registrar un cliente mayor de 18 años con teléfono de 10 a 15 dígitos. Probar con un menor de edad para comprobar que se rechaza.
3. **Vehículos:** verificar que `GHI-302-C` está en `FALLA_MECANICA` y `DEF-201-B` está `RENTADO`. Probar registrar uno nuevo y cambiar el estado de uno disponible a `FALLA_MECANICA`.
4. **Rentas:** crear una renta con un cliente y un vehículo `DISPONIBLE`. Comprobar que el vehículo deja de aparecer en disponibles y cambia a `RENTADO`.
5. **Devoluciones:** en la tabla de rentas activas probar:
   - **Devolver (OK):** finaliza la renta y vuelve el vehículo a `DISPONIBLE`.
   - **Devolver (Falla):** finaliza la renta y deja el vehículo en `FALLA_MECANICA`.
6. **Reportes:** revisar las pestañas de disponibilidad, rentas activas y rentas realizadas.

## Notas sobre el estado de la entrega

- **Versiones:** `pom.xml` y `package.json` declaran `Spring Boot 4.2.0`, `Java 21`, `Angular 22` y `Node.js 24 LTS` conforme al documento. Si en el equipo donde se evalúe alguna versión no se descarga del repositorio, basta ajustar el número en `pom.xml` o `package.json`.
- **Alcance reducido:** se incluyeron pruebas unitarias solo en el backend (`RentaServiceTest.java`); no hay pruebas de frontend ni endpoints `DELETE`/`PUT` porque se mantuvo la operación mínima solicitada.

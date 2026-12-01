# BISTRO Restaurante & Barra - Backend API REST (Spring Boot)

API RESTful desarrollada con **Spring Boot 3.5**, **Spring Data JPA**, **Spring Security + JWT**, **PostgreSQL (Supabase)** y documentación interactiva **Swagger / OpenAPI 3**.

Proyecto correspondiente a la **Evaluación Parcial N° 3 - DSY1104 Desarrollo Fullstack II (Duoc UC)**.

## Arquitectura y Modelo Relacional
Tablas gestionadas por Hibernate/JPA:
- `usuario` (RUT, correo, contraseña BCrypt, rol `ADMIN` / `VENDEDOR` / `CLIENTE`)
- `categoria` (familias gastronómicas)
- `producto` (carta digital, precio oferta, stock, stock crítico)
- `boleta` (órdenes/boletas de venta)
- `detalle_boleta` (ítems comprados y subtotales)
- `reserva` (reservas de mesa con pre-orden y contacto Gmail)

## Endpoints Versionados (`/api/v1/...`)
- **Swagger UI**: `/swagger-ui.html`
- **Auth JWT**: `POST /api/v1/auth/login`, `POST /api/v1/auth/register`, `POST /api/v1/auth/refresh`, `GET /api/v1/auth/me`
- **Productos**: `GET/POST/PUT/DELETE /api/v1/productos`, `/ofertas`, `/stock-critico`, `PATCH /{id}/reponer`
- **Categorías**: `GET/POST/PUT/DELETE /api/v1/categorias`
- **Boletas**: `GET/POST/PUT/DELETE /api/v1/boletas`, `/mias`, `/codigo/{codigo}`
- **Reservas**: `GET/POST/DELETE /api/v1/reservas`, `/codigo/{codigo}`
- **Usuarios**: `GET/PUT/DELETE /api/v1/usuarios`

## Cuentas Iniciales (DataSeeder)
- **Administrador (`ADMIN`)**: `22.007.178-2` / `admin123`
- **Vendedor (`VENDEDOR`)**: `11.111.111-1` / `bistro14`
- **Cliente (`CLIENTE`)**: `18.456.789-0` / `cliente123`

## Ejecución Local
```bash
./mvnw spring-boot:run
```
Pruebas de integración:
```bash
./mvnw test
```

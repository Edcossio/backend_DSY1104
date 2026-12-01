# Shinobi7 — POS & E-Commerce Backend (`pos-backend`)

API REST desarrollada con **Spring Boot** para la gestión de inventario, ventas en línea y Punto de Venta (POS) de figuras coleccionables **Shinobi7** (Evaluación Final Transversal — *DSY1104 Desarrollo Fullstack II*, Duoc UC).

## Tecnologías

- **Lenguaje y Framework:** Java 21, Spring Boot 3.3.3
- **Base de Datos:** MySQL + Spring Data JPA / Hibernate
- **Seguridad:** Spring Security (Stateless) + JWT (`jjwt` 0.12.5) + BCrypt
- **Documentación API:** SpringDoc OpenAPI 3 (Swagger UI)
- **Utilidades y Testing:** Lombok, Spring Validation, Actuator, JUnit 5, Testcontainers

## Arquitectura del Proyecto

```text
src/main/java/com/figuras/pos/
├── config/       # Seguridad (JWT, CORS), Swagger OpenAPI y carga inicial de datos
├── controller/   # Endpoints REST (/auth, /productos, /categorias, /pos, /ventas, /usuarios)
├── dto/          # Objetos de transferencia (Request / Response + ApiResponseDTO)
├── entity/       # Entidades JPA (Usuario, Producto, Turno, Venta, DetalleVenta, Pago, LogAuditoria)
├── exception/    # Manejo global de excepciones (@RestControllerAdvice)
├── mapper/       # Conversión entre Entidades y DTOs
├── repository/   # Interfaces JpaRepository y consultas JPQL
├── security/     # UserDetails, UserDetailsService y EntryPoint JWT
├── service/      # Lógica de negocio transaccional (@Transactional)
└── util/         # Validadores (RUN Módulo 11, dominios de correo, paginación)

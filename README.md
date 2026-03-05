# Sistema de Gestión de Órdenes de Pago

## Descripción

Sistema backend desarrollado en **Spring Boot** para la gestión de órdenes de pago con autenticación JWT, autorización basada en roles (RBAC), almacenamiento de facturas y notificación a sistemas externos.

---

## Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|------------|---------|-----------|
| Java | 17 | Lenguaje principal |
| Spring Boot | 3.5.11 | Framework backend |
| Spring Security | 6.x | Autenticación y autorización |
| Spring Data JPA | 3.x | Persistencia de datos |
| PostgreSQL | 16.x | Base de datos relacional |
| JWT (jjwt) | 0.12.5 | Tokens de autenticación |
| Lombok | 1.18.x | Reducción de boilerplate |
| Maven | 3.x | Gestión de dependencias |

---

## Decisiones Técnicas

### 1. Base de Datos: PostgreSQL
**Motivo:** Base de datos robusta, soporte completo para transacciones ACID, triggers y stored procedures requeridos por la prueba técnica. Ampliamente usado en producción.

### 2. Autenticación: JWT Stateless
**Motivo:** Permite escalabilidad horizontal sin necesidad de sesiones en servidor. El frontend puede almacenar el token y enviarlo en cada petición.

### 3. Almacenamiento de Archivos: Sistema Local
**Motivo:** Para desarrollo se usa almacenamiento local (`./uploads`). La arquitectura está preparada para cambiar a S3 implementando la interfaz `StorageService`.

### 4. Estados como VARCHAR
**Motivo:** Legibilidad en consultas SQL y logs de auditoría. El impacto en rendimiento es mínimo con pocos estados (PENDING, APPROVED, REJECTED).

### 5. Notificación Externa Asíncrona
**Motivo:** La notificación al sistema externo no bloquea el flujo de aprobación. Si falla, solo se registra en logs sin afectar la operación principal.

---

## Requisitos Previos

- Java 17+
- Maven 3.6+
- PostgreSQL 14+

---

## Configuración de Base de Datos

### 1. Crear base de datos y usuario

```sql
-- Conectar como superusuario (postgres)
CREATE DATABASE payments_orders_db;
CREATE USER payments_user WITH PASSWORD '123456';
GRANT ALL PRIVILEGES ON DATABASE payments_orders_db TO payments_user;

-- Conectar a la base de datos y dar permisos en schema
\c payments_orders_db
GRANT ALL ON SCHEMA public TO payments_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO payments_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO payments_user;
```

### 2. Ejecutar scripts SQL (después de iniciar la aplicación)

```bash
cd payments-orders
PGPASSWORD=123456 psql -h localhost -U payments_user -d payments_orders_db -f scripts/trigger_and_procedure.sql
```

---

## Ejecución del Backend

### Opción 1: Maven

```bash
cd payments-orders
./mvnw spring-boot:run
```

### Opción 2: JAR

```bash
cd payments-orders
./mvnw clean package -DskipTests
java -jar target/payments-orders-0.0.1-SNAPSHOT.jar
```

La aplicación estará disponible en: `http://localhost:8080`

---

## Endpoints de la API

### Autenticación

| Método | Endpoint | Descripción | Público |
|--------|----------|-------------|---------|
| POST | `/api/auth/register` | Registrar usuario | ✅ |
| POST | `/api/auth/login` | Iniciar sesión (retorna JWT) | ✅ |

### Órdenes de Pago

| Método | Endpoint | Descripción | ADMIN | OPERATOR |
|--------|----------|-------------|-------|----------|
| POST | `/api/orders` | Crear orden | ✅ | ✅ |
| GET | `/api/orders` | Listar órdenes | ✅ | ✅ |
| GET | `/api/orders/{id}` | Detalle de orden | ✅ | ✅ |
| GET | `/api/orders/filter` | Filtrar órdenes | ✅ | ❌ |
| POST | `/api/orders/{id}/approve` | Aprobar orden | ✅ | ❌ |
| POST | `/api/orders/{id}/reject` | Rechazar orden | ✅ | ❌ |
| POST | `/api/orders/{id}/invoice` | Subir factura | ✅ | ✅ |
| GET | `/api/orders/{id}/invoice` | Descargar factura | ✅ | ✅ |

### Health Check

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/health` | Estado del servicio |

---

## Ejemplos de Uso (cURL)

### 1. Registrar Usuario

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "admin123",
    "fullName": "Admin User",
    "role": "ADMIN"
  }'
```

### 2. Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "admin123"
  }'
```

### 3. Crear Orden (con token)

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Pago proveedor ABC",
    "amount": 1500.50,
    "beneficiary": "Proveedor ABC S.A."
  }'
```

### 4. Aprobar Orden

```bash
curl -X POST http://localhost:8080/api/orders/1/approve \
  -H "Authorization: Bearer <TOKEN>"
```

### 5. Subir Factura

```bash
curl -X POST http://localhost:8080/api/orders/1/invoice \
  -H "Authorization: Bearer <TOKEN>" \
  -F "file=@factura.pdf"
```

---

## Estados de Órdenes

```
┌─────────┐     approve      ┌──────────┐
│ PENDING │─────────────────▶│ APPROVED │
└─────────┘                  └──────────┘
     │
     │ reject
     ▼
┌──────────┐    archive SP   ┌──────────┐
│ REJECTED │────────────────▶│ ARCHIVED │
└──────────┘                 └──────────┘
```

---

## Estructura del Proyecto

```
src/main/java/com/neodev/payments_orders/
├── config/
│   ├── RestTemplateConfig.java    # Cliente HTTP con timeouts
│   └── SecurityConfig.java        # JWT + RBAC
├── controller/
│   ├── AuthController.java        # Login/Registro
│   ├── HealthController.java      # Health check
│   ├── InvoiceController.java     # Upload/Download facturas
│   └── PaymentOrderController.java # CRUD órdenes
├── dto/
│   ├── ApiError.java              # Formato de errores
│   ├── AuthResponse.java          # Respuesta login
│   ├── CreateOrderRequest.java    # Crear orden
│   ├── LoginRequest.java          # Request login
│   ├── OrderApprovalNotification.java # Notificación externa
│   ├── OrderFilterRequest.java    # Filtros de búsqueda
│   ├── OrderResponse.java         # Respuesta orden
│   └── RegisterRequest.java       # Request registro
├── entity/
│   ├── AppUser.java               # Usuario
│   ├── OrderStatus.java           # Enum estados
│   ├── OrderStatusLog.java        # Auditoría
│   ├── PaymentOrder.java          # Orden de pago
│   └── UserRole.java              # Enum roles
├── exception/
│   ├── ExternalIntegrationException.java
│   ├── GlobalExceptionHandler.java # Manejo centralizado
│   ├── InvalidStateTransitionException.java
│   ├── ResourceNotFoundException.java
│   └── StorageException.java
├── repository/
│   ├── AppUserRepository.java
│   ├── OrderStatusLogRepository.java
│   └── PaymentOrderRepository.java
├── security/
│   ├── CustomUserDetailsService.java # Carga usuarios
│   ├── JwtAuthFilter.java         # Filtro JWT
│   └── JwtService.java            # Generación/validación JWT
└── service/
    ├── AuthService.java           # Lógica autenticación
    ├── ExternalNotificationService.java # Notificación externa
    ├── LocalStorageService.java   # Almacenamiento local
    ├── PaymentOrderService.java   # Lógica de negocio
    └── StorageService.java        # Interfaz storage
```

---

## Scripts SQL

### Trigger de Auditoría

El trigger `trg_payment_order_status_log` registra automáticamente cada cambio de estado en la tabla `order_status_log`.

### Stored Procedure de Archivado

```sql
-- Archivar órdenes rechazadas anteriores a una fecha
CALL sp_archive_rejected_orders('2024-01-01 00:00:00');
```

---

## Variables de Entorno

| Variable | Descripción | Valor por defecto |
|----------|-------------|-------------------|
| `spring.datasource.url` | URL de PostgreSQL | `jdbc:postgresql://localhost:5432/payments_orders_db` |
| `spring.datasource.username` | Usuario BD | `payments_user` |
| `spring.datasource.password` | Contraseña BD | `123456` |
| `jwt.secret` | Clave secreta JWT | (configurada) |
| `jwt.expiration` | Expiración token (ms) | `86400000` (24h) |
| `storage.local.path` | Ruta almacenamiento | `./uploads` |
| `external.api.notification-url` | URL sistema externo | `https://dummyjson.com/...` |

---

## Funcionalidades Implementadas

- [x] API CRUD de órdenes de pago
- [x] Autenticación JWT
- [x] Autorización por roles (RBAC)
- [x] Estados de orden (PENDING, APPROVED, REJECTED)
- [x] Validación de transiciones de estado
- [x] Almacenamiento de facturas (local)
- [x] Notificación a sistema externo
- [x] Manejo de timeouts y errores HTTP
- [x] Trigger de auditoría SQL
- [x] Stored Procedure de archivado
- [x] Manejo centralizado de excepciones
- [x] Validación de DTOs

---

## Funcionalidades Pendientes (Frontend)

- [ ] Pantalla de login
- [ ] Dashboard con menú dinámico
- [ ] Lista de órdenes con filtros
- [ ] Formulario de creación de orden
- [ ] Detalle de orden con acciones
- [ ] Carga y visualización de facturas

---

## Autor

Desarrollado como prueba técnica para posición Fullstack Developer.

---

## Licencia

Este proyecto es de uso exclusivo para evaluación técnica.


# 🐾 Vet Clinic API

API REST para la gestión integral de una clínica veterinaria, desarrollada con Java 17 y Spring Boot 3.5.

## 🛠️ Tecnologías

- **Java 17** + **Spring Boot 3.5**
- **Spring Security** + **JWT** (autenticación stateless)
- **Spring Data JPA** + **Hibernate**
- **H2** (desarrollo) / **PostgreSQL** (producción)
- **Springdoc OpenAPI** / Swagger UI
- **Lombok**
- **JUnit 5** + **Mockito**

## 📐 Arquitectura

Arquitectura en capas estricta siguiendo el patrón REST:

Controller → Service → Repository → Base de datos

- **DTOs** de entrada y salida separados (nunca se exponen entidades JPA directamente)
- **Mappers** como componentes independientes
- **GlobalExceptionHandler** centralizado con `@RestControllerAdvice`
- Perfiles de configuración separados (`dev` con H2, `prod` con PostgreSQL)

## 📋 Funcionalidades

- ✅ Gestión de propietarios, mascotas y veterinarios
- ✅ Gestión de citas con **validación de solapamiento** por veterinario
- ✅ Validación de horario de clínica (lunes-sábado, 09:00-20:00)
- ✅ Historial médico vinculado a mascota y cita
- ✅ Autenticación con JWT y control de acceso por rol (ADMIN / VET / RECEPTION)
- ✅ Documentación automática con Swagger UI

## 🗄️ Modelo de datos

Owner (1) ──── (N) Pet (1) ──── (N) Appointment (1) ──── (1) MedicalRecord

Pet (1) ──── (N) MedicalRecord

Appointment (N) ──── (1) Vet

## 🚀 Cómo ejecutar en local

### Requisitos
- Java 17+
- Maven (incluido vía wrapper)

### Pasos

```bash
# Clonar el repositorio
git clone https://github.com/TU_USUARIO/vet-clinic-api.git
cd vet-clinic-api

# Arrancar en perfil de desarrollo (H2 en memoria)
./mvnw spring-boot:run
```

La aplicación arranca en `http://localhost:8080`

### Accesos en desarrollo

| Herramienta | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| H2 Console | http://localhost:8080/h2-console |

**H2 Console:** JDBC URL `jdbc:h2:mem:vetclinicdb` · User: `sa` · Password: *(vacío)*

## 🔐 Autenticación

La API usa JWT. Para obtener un token:

```http
POST /api/auth/register
Content-Type: application/json

{
  "email": "admin@vetclinic.com",
  "password": "Admin1234",
  "rol": "ADMIN"
}
```

Incluye el token en las siguientes peticiones:

Authorization: Bearer <token>

En Swagger UI usa el botón **Authorize** para introducirlo.

## 📡 Endpoints principales

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/auth/register` | Registrar usuario (solo ADMIN) |
| POST | `/api/auth/login` | Login → devuelve JWT |
| GET | `/api/owners` | Listar propietarios |
| POST | `/api/owners` | Crear propietario |
| GET | `/api/pets/owner/{ownerId}` | Mascotas de un propietario |
| POST | `/api/appointments` | Crear cita (valida solapamiento) |
| PATCH | `/api/appointments/{id}/cancel` | Cancelar cita |
| GET | `/api/records/pet/{petId}` | Historial médico de una mascota |

Documentación completa en Swagger UI.

## 🧪 Tests

```bash
./mvnw test
```

- Tests unitarios del `AppointmentService` (lógica de solapamiento, validación de horario)
- Tests de integración de controllers con MockMvc

## 🗺️ Roadmap para implementar en las siguientes versiones

- [ ] Portal para propietarios (app frontend React)
- [ ] Notificaciones por email al crear/cancelar citas
- [ ] Exportación de historial médico en PDF
- [ ] Despliegue en Railway/Render con PostgreSQL

## 👩‍💻 Autora

**Ariadna** 

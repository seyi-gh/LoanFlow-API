<div align="center">

# LoanFlow API

Backend de LoanFlow, una API REST para gestion de solicitudes de credito con autenticacion JWT, control de acceso por roles, evaluacion automatica de riesgo, revision humana, adjuntos y panel administrativo.

<p>
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5.13-6db33f?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot 3.5.13">
  <img src="https://img.shields.io/badge/Java-21-007396?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21">
  <img src="https://img.shields.io/badge/PostgreSQL-15+-316192?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL">
  <img src="https://img.shields.io/badge/JWT-Secured-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white" alt="JWT Secured">
  <img src="https://img.shields.io/badge/OpenAPI-Swagger-85EA2D?style=for-the-badge&logo=swagger&logoColor=black" alt="Swagger">
</p>

</div>

## Demo de API

- Documentacion interactiva: `/swagger-ui.html`
- OpenAPI JSON: `/api-docs`

## Tabla de contenido

1. [Vision del proyecto](#vision-del-proyecto)
2. [Como funciona la API](#como-funciona-la-api)
3. [Roles y flujos](#roles-y-flujos)
4. [Stack y versiones](#stack-y-versiones)
5. [Arquitectura backend](#arquitectura-backend)
6. [Endpoints principales](#endpoints-principales)
7. [Configuracion](#configuracion)
8. [Ejecucion local](#ejecucion-local)
9. [Docker](#docker)
10. [Estructura del proyecto](#estructura-del-proyecto)
11. [Decisiones tecnicas](#decisiones-tecnicas)
12. [Pruebas y observabilidad](#pruebas-y-observabilidad)

## Vision del proyecto

LoanFlow API fue construida para modelar un flujo de negocio real de evaluacion de credito con una base tecnica limpia y mantenible.

- Autenticacion con JWT sin estado.
- Autorizacion por roles con reglas a nivel de endpoint y metodo.
- Persistencia relacional con Spring Data JPA y PostgreSQL.
- Evaluacion de solicitudes con score de riesgo y decision automatica.
- Revision manual por analistas para casos pendientes.
- Gestion de archivos adjuntos por solicitud.
- Panel administrativo para usuarios y estadisticas.
- Manejo consistente de errores, CORS, seguridad HTTP y rate limiting.

## Como funciona la API

El flujo principal es el siguiente:

1. El usuario se registra o inicia sesion en `/api/auth`.
2. El backend devuelve un token JWT, el rol y la fecha de expiracion.
3. El cliente adjunta el token en `Authorization: Bearer <token>`.
4. La API valida el token con un filtro JWT estateless.
5. Segun el rol, el usuario accede a solicitudes, revision, adjuntos o administracion.
6. Si el token es invalido o expira, el backend responde con errores REST consistentes.

La aplicacion prioriza claridad operacional: cada respuesta devuelve informacion util para que el frontend pueda mostrar estado, decision, score, adjuntos y estadisticas sin logica duplicada.

## Roles y flujos

### APPLICANT

El solicitante puede:

- Crear nuevas solicitudes de prestamo.
- Consultar sus solicitudes propias.
- Ver el detalle de una solicitud.
- Revisar estado, score de riesgo y fecha de creacion.

Estados de negocio expuestos por la API:

- `PENDING`
- `AUTO_APPROVED`
- `AUTO_REJECTED`
- `APPROVED`
- `REJECTED`

### ANALYST

El analista puede:

- Listar solicitudes pendientes.
- Consultar una solicitud como analista.
- Aprobar o rechazar una solicitud con notas opcionales.
- Cargar archivos adjuntos a una solicitud.
- Listar y descargar adjuntos.

### ADMIN

El administrador puede:

- Ver todos los usuarios.
- Cambiar roles de usuario.
- Consultar estadisticas globales del sistema.
- Acceder a la gestion de adjuntos igual que un analista.

## Stack y versiones

| Tecnologia | Version | Uso principal |
| --- | --- | --- |
| Spring Boot | 3.5.13 | Framework principal |
| Java | 21 | Runtime y compilacion |
| Spring Data JPA | - | Persistencia y repositorios |
| Spring Security | - | Autenticacion y autorizacion |
| Spring Validation | - | Validacion de request DTOs |
| PostgreSQL | - | Base de datos relacional |
| JSON Web Token | 0.12.3 | Sesion sin estado |
| Springdoc OpenAPI | 2.8.6 | Documentacion Swagger |
| Lombok | - | Reduccion de boilerplate |

## Arquitectura backend

### Capa web

- Controllers REST en `src/main/java/com/example/demo/controller`.
- DTOs de entrada y salida en `src/main/java/com/example/demo/dto`.
- Validacion con `jakarta.validation`.

### Capa de negocio

- Servicios en `src/main/java/com/example/demo/service`.
- `AuthService` para registro e inicio de sesion.
- `LoanService` para creacion, consulta y revision de solicitudes.
- `AttachmentService` para subida, listado y descarga de archivos.
- `AdminService` para usuarios y estadisticas.
- `ScoringService` para calculo de riesgo y decisiones automaticas.

### Capa de persistencia

- Entidades JPA en `src/main/java/com/example/demo/model`.
- Repositorios Spring Data en `src/main/java/com/example/demo/repository`.
- Base relacional PostgreSQL con `ddl-auto=update` en desarrollo.

### Capa de seguridad

- `JwtFilter` para autenticacion por token.
- `RateLimitingFilter` para limitar intentos de login y registro.
- `SecurityConfig` para reglas de acceso, CORS, headers y sesiones stateless.
- `RestAuthenticationEntryPoint` y `RestAccessDeniedHandler` para errores REST consistentes.

### Capa transversal

- `GlobalExceptionHandler` para manejo centralizado de errores.
- `CorsConfig` para integracion con el frontend.
- `application.properties` para configuracion por entorno.

## Endpoints principales

### Auth

- `POST /api/auth/register`
- `POST /api/auth/login`

### Solicitudes de prestamo

- `POST /api/applications`
- `GET /api/applications/my`
- `GET /api/applications/{id}`
- `GET /api/applications/pending`
- `GET /api/applications/analyst/{id}`
- `POST /api/applications/{id}/review`

### Adjuntos

- `POST /api/applications/{id}/attachments`
- `GET /api/applications/{id}/attachments`
- `GET /api/attachments/{id}/download`

### Administracion

- `GET /api/admin/users`
- `PATCH /api/admin/users/{id}/role`
- `GET /api/admin/stats`

## Respuestas principales

### AuthResponse

La autenticacion responde con:

- `token`
- `role`
- `expiresAt`

### LoanApplicationRequest

Una solicitud requiere:

- `amount`
- `monthlyIncome`
- `employmentMonths`
- `purpose`

### LoanApplicationResponse

El backend devuelve por solicitud:

- `id`
- `amount`
- `monthlyIncome`
- `employmentMonths`
- `purpose`
- `riskScore`
- `status`
- `createdAt`

### AttachmentResponse

Cada adjunto expone:

- `id`
- `fileName`
- `contentType`
- `sizeBytes`
- `uploadedBy`
- `createdAt`

### UserResponse

La gestion de usuarios devuelve:

- `id`
- `email`
- `role`
- `createdAt`

### StatsResponse

Las estadisticas administrativas incluyen:

- `total`
- `pendientes`
- `aprobadas`
- `rechazadas`
- `montoPromedio`

## Configuracion

La aplicacion lee sus valores desde variables de entorno y define defaults de desarrollo en `src/main/resources/application.properties`.

### Variables principales

`DB_PASSWORD` y `APP_JWT_SECRET` son obligatorias: la API no arranca sin ellas. Genera el secreto con `openssl rand -base64 48`.

```env
DB_URL=jdbc:postgresql://localhost:5432/loanflow
DB_USERNAME=postgres
DB_PASSWORD=<tu_password>
APP_JWT_SECRET=<minimo_32_caracteres_aleatorios>
APP_JWT_EXPIRATION=86400000
APP_JWT_ISSUER=loanflow-api
APP_CORS_ALLOWED_ORIGIN_PATTERNS=http://localhost:3000,https://*.vercel.app
APP_RATE_LIMIT_LOGIN_ATTEMPTS=10
APP_RATE_LIMIT_REGISTER_ATTEMPTS=5
APP_RATE_LIMIT_WINDOW_SECONDS=60
APP_UPLOAD_ROOT_DIR=./storage/attachments
APP_UPLOAD_MAX_FILE_SIZE_BYTES=5242880
APP_MULTIPART_MAX_FILE_SIZE=5MB
APP_MULTIPART_MAX_REQUEST_SIZE=5MB
APP_SHOW_SQL=true
APP_ENABLE_DOCS=true
PORT=8080
```

### Notas de configuracion

- El servidor usa `server.port=${PORT:8080}` para funcionar en entornos como Railway o Docker.
- La documentacion Swagger se puede desactivar con `APP_ENABLE_DOCS=false`.
- El backend valida origenes CORS por patrones, lo que facilita deploy en frontend local y Vercel.
- La carga de archivos tiene limite por request y por archivo.

## Ejecucion local

### Requisitos

- Java 21
- Maven 3.9+ o el wrapper incluido
- PostgreSQL 15 o superior

### 1. Clonar dependencias

```bash
./mvnw dependency:go-offline
```

### 2. Configurar base de datos

Crear la base `loanflow` y exportar las variables necesarias o editar `application.properties` para desarrollo local.

### 3. Ejecutar la aplicacion

```bash
./mvnw spring-boot:run
```

### 4. Abrir la documentacion

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`

### 5. Probar manualmente

El archivo `test.http` contiene ejemplos utiles para ejecutar peticiones desde VS Code.

## Docker

El proyecto incluye un `Dockerfile` multi-stage para compilar con JDK 21 y ejecutar con una imagen distroless no root.

### Build

```bash
docker build -t loanflow-api .
```

### Run

```bash
docker run --rm -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5432/loanflow \
  -e DB_USERNAME=postgres \
  -e DB_PASSWORD=postgres \
  -e APP_JWT_SECRET="$(openssl rand -base64 48)" \
  loanflow-api
```

### Observaciones de despliegue

- La imagen final usa `gcr.io/distroless/java21-debian12:nonroot`.
- El puerto se toma desde `PORT` cuando el entorno lo inyecta.
- La estrategia evita depender de shell en el `ENTRYPOINT`.

## Estructura del proyecto

```text
src/main/java/com/example/demo/
  LoanflowApplication.java
  config/
    CorsConfig.java
    GlobalExceptionHandler.java
  controller/
    AdminController.java
    AttachmentController.java
    AuthController.java
    LoanController.java
  dto/
    AttachmentResponse.java
    AuthResponse.java
    ChangeRoleRequest.java
    LoanApplicationRequest.java
    LoanApplicationResponse.java
    LoanReviewRequest.java
    LoginRequest.java
    RegisterRequest.java
    StatsResponse.java
    UserResponse.java
  enums/
    Decision.java
    LoanStatus.java
    Role.java
  model/
    LoanApplication.java
    LoanAttachment.java
    LoanReview.java
    User.java
  repository/
    LoanApplicationRepository.java
    LoanAttachmentRepository.java
    LoanReviewRepository.java
    UserRepository.java
  security/
    JwtFilter.java
    JwtUtil.java
    RateLimitingFilter.java
    RestAccessDeniedHandler.java
    RestAuthenticationEntryPoint.java
    SecurityConfig.java
    UserDetailsServiceImpl.java
  service/
    AdminService.java
    AttachmentService.java
    AuthService.java
    LoanService.java
    ScoringService.java
src/main/resources/
  application.properties
test.http
Dockerfile
pom.xml
```

## Decisiones tecnicas

- JWT stateless para simplificar escalado horizontal.
- Autorizacion por rol a nivel de endpoint y metodo con `@PreAuthorize`.
- DTOs separados de las entidades para controlar el contrato HTTP.
- `RestAuthenticationEntryPoint` y `RestAccessDeniedHandler` para no mezclar errores HTML con una API JSON.
- `RateLimitingFilter` para endurecer login y registro.
- `ScoringService` para encapsular la logica de riesgo y mantener el controlador delgado.
- `open-in-view=false` para evitar cargas involuntarias de JPA en capa web.

## Pruebas y observabilidad

- El proyecto incluye pruebas en `src/test/java` con Spring Boot Test y Spring Security Test.
- Los reportes de ejecucion quedan en `target/surefire-reports`.
- Springdoc permite inspeccionar rapidamente contratos, respuestas y modelos sin herramientas externas.

## Enfoque para portafolio

Este backend esta pensado para demostrar capacidad real en:

- Diseno de una API REST con dominio claro.
- Seguridad con JWT, roles y rate limiting.
- Integracion con PostgreSQL y Spring Data JPA.
- Manejo de archivos y respuestas binarias.
- Separacion limpia entre controller, service, repository y security.
- Preparacion para despliegue en contenedores y entornos con puerto dinamico.

## Autor
- Desarrollado por Seyi
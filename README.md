# JLN HIRE

> Aplicación web para gestionar ofertas de empleo, candidatos y la planificación de entrevistas laborales. Incluye vistas para las empresas y para los candidatos, y una API REST documentada.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.x-brightgreen)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-vistas-005f0f)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![Estado](https://img.shields.io/badge/estado-en%20desarrollo-yellow)

## Índice

1. [¿Qué es JLN HIRE?](#qué-es-jln-hire)
2. [Problema que resuelve](#problema-que-resuelve)
3. [Cómo funciona](#cómo-funciona)
4. [Funcionalidades del MVP](#funcionalidades-del-mvp)
5. [Tecnologías](#tecnologías)
6. [Arquitectura](#arquitectura)
7. [Vistas](#vistas)
8. [Modelo de datos](#modelo-de-datos)
9. [Rutas web y endpoints de la API](#rutas-web-y-endpoints-de-la-api)
10. [Seguridad](#seguridad)
11. [Puesta en marcha](#puesta-en-marcha)
12. [Pruebas](#pruebas)
13. [Documentación de la API](#documentación-de-la-api)
14. [Flujo de trabajo del equipo](#flujo-de-trabajo-del-equipo)
15. [Planificación](#planificación)
16. [Más allá del MVP](#más-allá-del-mvp)
17. [Equipo](#equipo)

---

## ¿Qué es JLN HIRE?

JLN HIRE es una aplicación web para empresas que hacen procesos de selección.

Permite centralizar tres cosas:

- Las **ofertas** de empleo.
- Los **candidatos** y sus candidaturas.
- La **planificación de entrevistas**.

La función principal es la **gestión de disponibilidad**. La empresa envía un enlace único al candidato. El candidato marca cuándo puede hacer la entrevista. La empresa propone una fecha y el candidato la confirma o la rechaza.

> **Alcance:** aplicación Spring Boot con **vistas renderizadas en el servidor (Thymeleaf)** y una **API REST** que reutiliza la misma lógica de negocio. No hay frontend separado (React, Angular, etc.). La API se puede probar con Swagger UI o Postman.

## Problema que resuelve

Organizar entrevistas por correo es lento y confuso:

- Muchos correos para encontrar una fecha.
- Horarios difíciles de coordinar entre varios candidatos.
- Información repartida en varios sitios.
- Confusión con fechas y horas.
- Falta de seguimiento del estado de cada entrevista.

JLN HIRE ofrece un servicio centralizado que evita estos problemas.

## Cómo funciona

Hay dos tipos de acceso:

| Acceso | Quién | Cómo |
|---|---|---|
| Privado | Empresas | Registro y login (formulario con sesión en las vistas, JWT en la API) |
| Público controlado | Candidatos | Enlace único con token seguro y caducidad |

Los candidatos **no necesitan cuenta**: abren el enlace que reciben y ven una página con su disponibilidad o con la propuesta de entrevista.

### Flujo completo

```text
Empresa → Oferta → Candidato → Candidatura → Disponibilidad → Propuesta → Confirmación → Entrevista
```

1. La empresa se registra.
2. Crea una oferta de empleo.
3. Registra candidatos.
4. Asocia candidatos a la oferta (se crea una *candidatura*).
5. Genera un enlace de disponibilidad por candidatura.
6. El candidato abre el enlace e indica sus franjas horarias.
7. La empresa consulta las disponibilidades.
8. La empresa propone fecha y hora.
9. El candidato acepta o rechaza desde su enlace.
10. La entrevista queda registrada con su estado.

## Funcionalidades del MVP

### 1. Autenticación y usuarios

- Registro de empresas e inicio de sesión.
- Perfil básico de empresa.
- Contraseñas con BCrypt.
- Vistas: login con sesión. API: autenticación stateless con JWT.
- Control de acceso por roles.

### 2. Ofertas de empleo

- Crear, consultar, editar y cerrar ofertas.
- Campos: título, descripción, departamento, ubicación, fecha de publicación, estado.
- Estados: `DRAFT`, `ACTIVE`, `CLOSED`.

### 3. Candidatos y candidaturas

- Registrar y modificar candidatos.
- Asociarlos a ofertas mediante la entidad `Application` (candidatura).
- Una persona puede participar en varios procesos sin duplicar sus datos.
- Estados de candidatura: `PENDING`, `IN_PROCESS`, `ACCEPTED`, `REJECTED`, `WITHDRAWN`.

### 4. Disponibilidad

- Generar y validar enlaces únicos con caducidad.
- El candidato registra varias franjas horarias.
- Puede modificarlas mientras el plazo esté abierto.
- La empresa consulta las franjas recibidas.

Reglas de negocio:

- No se permiten fechas pasadas.
- Se validan las franjas horarias y se evitan duplicados.
- Un enlace solo da acceso a **su** candidatura.
- Los enlaces caducan.

### 5. Entrevistas

- Crear, modificar, cancelar y consultar entrevistas.
- Confirmar o rechazar propuestas (lado candidato).
- Consultar por candidatura, por estado y próximas entrevistas.
- Estados: `PENDING`, `CONFIRMED`, `REJECTED`, `CANCELLED`, `COMPLETED`.

Reglas de negocio:

- Toda entrevista pertenece a una candidatura.
- La propuesta no es definitiva hasta que el candidato la acepta.
- No se permiten fechas pasadas.
- La entrevista tiene hora de inicio y de fin, y debe caer dentro de la disponibilidad del candidato.
- No puede haber conflictos de horario con el mismo entrevistador.

### 6. Estadísticas

- Ofertas activas.
- Total de candidatos y candidaturas.
- Entrevistas pendientes, confirmadas y realizadas.
- Próximas entrevistas.

### Mejoras técnicas incluidas

- Paginación (`Pageable`).
- Búsqueda y filtros.
- Validaciones con Jakarta Bean Validation (en formularios y en la API).
- Gestión centralizada de errores (`@RestControllerAdvice` para la API y `@ControllerAdvice` para las vistas).
- Transacciones con `@Transactional`.
- Esquema de base de datos generado por Hibernate a partir de las entidades.
- Patrón *Post/Redirect/Get* con mensajes flash en los formularios.

## Tecnologías

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje principal |
| Spring Boot | Framework |
| Spring MVC | Controladores web y API REST |
| **Thymeleaf** | **Motor de plantillas para las vistas** |
| Spring Security | Autenticación y autorización (sesión en vistas, JWT en la API) |
| Spring Data JPA + Hibernate | Persistencia |
| PostgreSQL | Base de datos |
| Jakarta Validation | Validaciones |
| Lombok | Menos código repetitivo en entidades y DTO |
| Springdoc OpenAPI | Documentación de la API (Swagger UI) |
| JUnit 5, Mockito, MockMvc, Testcontainers | Pruebas |
| Maven (wrapper `mvnw`) | Dependencias y build |
| Git + GitHub | Control de versiones y colaboración |
| Postman | Pruebas manuales de la API |
| Docker / Docker Compose | Entorno reproducible |

> Las vistas usan HTML + CSS propio y Thymeleaf (con fragmentos para el layout). Se puede añadir una librería CSS como Bootstrap si el equipo lo decide.

**Estado actual del `pom.xml`:** ya incluye Thymeleaf, Spring MVC, Security, Data JPA, Validation, Lombok, el soporte de Docker Compose y Testcontainers. **Pendiente de añadir:** Springdoc OpenAPI, una librería JWT y, si se quiere usar `sec:authorize` en las plantillas, `thymeleaf-extras-springsecurity`.

## Arquitectura

Aplicación **monolítica por capas**. No usa microservicios: el tamaño del proyecto no lo justifica.

| Capa | Responsabilidad |
|---|---|
| `controller.web` | Recibe peticiones del navegador, prepara el modelo y devuelve el nombre de una **vista** |
| `controller.api` | Recibe peticiones REST y devuelve JSON |
| `service` | Reglas de negocio |
| `repository` | Acceso a PostgreSQL |
| `entity` | Entidades persistidas |
| `dto` | Objetos de entrada y salida de la API |
| `form` | Objetos que respaldan los formularios de las vistas |
| `mapper` | Conversión entidad ↔ DTO / formulario |
| `config` | Configuración general |
| `security` | Autenticación y autorización |
| `exception` | Excepciones y manejo centralizado de errores |

### Reglas de la arquitectura

- Los controladores **no contienen lógica de negocio**: solo reciben datos, llaman al servicio y devuelven la respuesta o la vista.
- Los controladores web y los de la API **comparten los mismos servicios**. La lógica nunca se duplica.
- Los servicios **no conocen** nada de HTTP, de Thymeleaf ni de la sesión.
- Los controladores **nunca usan repositorios** directamente.
- Las entidades nunca llegan a la vista ni a la API: se usan `dto` y `form`.

```mermaid
flowchart LR
    B[Navegador] --> W[controller.web]
    C[Postman / cliente] --> A[controller.api]
    W --> S[service]
    A --> S
    S --> R[repository]
    R --> D[(PostgreSQL)]
    W -. devuelve .-> V[templates Thymeleaf]
```

### Estructura del proyecto

El proyecto está en la raíz del repositorio (no hay carpeta `backend/`).

```text
jln-hire/
├── pom.xml
├── compose.yaml
└── src/
    ├── main/
    │   ├── java/com/infantaelena/jlnhire/
    │   │   ├── config/
    │   │   ├── controller/
    │   │   │   ├── api/
    │   │   │   └── web/
    │   │   ├── dto/
    │   │   ├── entity/
    │   │   ├── exception/
    │   │   ├── form/
    │   │   ├── mapper/
    │   │   ├── repository/
    │   │   ├── security/
    │   │   ├── service/
    │   │   └── JlnHireApplication.java
    │   └── resources/
    │       ├── application.properties
    │       ├── static/
    │       │   ├── css/
    │       │   └── js/
    │       └── templates/
    │           ├── fragments/
    │           ├── auth/
    │           ├── offers/
    │           ├── candidates/
    │           ├── applications/
    │           ├── interviews/
    │           ├── dashboard/
    │           ├── public/
    │           └── error/
    └── test/
```

## Vistas

Las vistas se renderizan en el servidor con Thymeleaf. Cada carpeta de `templates/` corresponde a un recurso y todas reutilizan un layout común definido en `fragments/`.

| Zona | Vistas |
|---|---|
| Autenticación | Login, registro de empresa |
| Panel (dashboard) | Resumen de estadísticas y próximas entrevistas |
| Ofertas | Listado (con filtros y paginación), detalle, formulario crear/editar |
| Candidatos | Listado, detalle, formulario crear/editar |
| Candidaturas | Listado por oferta, detalle de candidatura, generar enlace de disponibilidad |
| Entrevistas | Listado, detalle, formulario de propuesta, cancelar |
| **Públicas (candidato)** | **Registrar disponibilidad, aceptar o rechazar la propuesta, páginas de enlace caducado o no válido** |
| Errores | 403, 404 y 500 |

Convenciones:

- Las plantillas solo reciben `dto` o `form`, nunca entidades.
- Los errores de validación se muestran junto a cada campo del formulario.
- Después de cada `POST` correcto se redirige (`redirect:`) y se muestra un mensaje flash.
- Las páginas públicas no muestran datos de otras candidaturas ni de otras empresas.

## Modelo de datos

```mermaid
erDiagram
    COMPANY ||--o{ USER : has
    COMPANY ||--o{ OFFER : publishes
    COMPANY ||--o{ CANDIDATE : manages
    OFFER ||--o{ APPLICATION : receives
    CANDIDATE ||--o{ APPLICATION : submits
    APPLICATION ||--o{ CANDIDATE_LINK : generates
    APPLICATION ||--o{ AVAILABILITY : declares
    APPLICATION ||--o{ INTERVIEW : has
    USER ||--o{ INTERVIEW : conducts
```

| Entidad | Descripción |
|---|---|
| `Company` | Empresa |
| `User` | Credenciales, perfil y rol |
| `Offer` | Oferta de empleo |
| `Candidate` | Datos personales del candidato |
| `Application` | Relación candidato–oferta (candidatura) |
| `CandidateLink` | Enlace público de una candidatura: token, caducidad y estado |
| `Availability` | Franja horaria (inicio y fin) indicada por el candidato |
| `Interview` | Inicio, fin, estado y entrevistador |

Decisiones de diseño:

- Las fechas y horas se guardan en **UTC** y se muestran en la zona horaria de la empresa.
- En base de datos solo se guarda el **hash** del token del enlace, no el token en claro.
- El mismo `CandidateLink` sirve para indicar disponibilidad y para responder a la propuesta.

> El modelo es inicial y puede cambiar según las decisiones del equipo.

## Rutas web y endpoints de la API

Las rutas definitivas se acuerdan en equipo. Resumen actual.

### Rutas web (vistas)

| Zona | Ejemplos |
|---|---|
| Autenticación | `GET/POST /login`, `GET/POST /register`, `POST /logout` |
| Panel | `GET /dashboard` |
| Ofertas | `GET /offers`, `GET /offers/new`, `POST /offers`, `GET /offers/{id}`, `GET /offers/{id}/edit`, `POST /offers/{id}/close` |
| Candidatos | `GET /candidates`, `GET /candidates/new`, `GET /candidates/{id}` |
| Candidaturas | `GET /applications/{id}`, `POST /applications/{id}/availability-link` |
| Entrevistas | `GET /interviews`, `GET /interviews/new?applicationId={id}`, `POST /interviews/{id}/cancel` |
| Públicas | `GET/POST /public/availability/{token}`, `GET /public/interviews/{token}`, `POST /public/interviews/{token}/accept`, `.../reject` |

### API REST

| Recurso | Ejemplos |
|---|---|
| Autenticación | `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me` |
| Empresa y usuarios | `GET/PUT /api/companies/me`, `/api/users` |
| Ofertas | `/api/offers`, `PATCH /api/offers/{id}/status` |
| Candidatos | `/api/candidates` |
| Candidaturas | `/api/applications`, `GET /api/offers/{id}/applications` |
| Disponibilidad (privado) | `POST /api/applications/{id}/availability-link`, `GET /api/applications/{id}/availabilities` |
| Disponibilidad (público) | `GET/POST/PUT /api/public/availability/{token}` |
| Entrevistas (privado) | `/api/interviews`, `PATCH /api/interviews/{id}/cancel` |
| Entrevistas (público) | `POST /api/public/interviews/{token}/accept`, `.../reject` |
| Estadísticas | `GET /api/dashboard/summary`, `/interviews`, `/offers` |

Ejemplos de paginación y filtros:

```http
GET /offers?page=0&size=10
GET /api/offers?page=0&size=10
GET /api/interviews?status=CONFIRMED
```

### Convenciones

- La API responde en JSON; las vistas, en HTML.
- Códigos HTTP apropiados (`400`, `401`, `403`, `404`, `409`, `500`).
- Se usan DTO y formularios: las entidades nunca se exponen.
- Nombres en inglés para rutas, clases, atributos y plantillas.
- Las rutas privadas exigen autenticación.
- Las rutas públicas tienen permisos limitados.

Formato de error de la API:

```json
{
  "timestamp": "2027-01-15T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Offer not found",
  "path": "/api/offers/25"
}
```

## Seguridad

Hay dos cadenas de seguridad independientes (`SecurityFilterChain`):

| Zona | Rutas | Mecanismo |
|---|---|---|
| Vistas | `/**` | Login con formulario y sesión, protección CSRF activada |
| API | `/api/**` | JWT, sin sesión, CSRF desactivado |
| Públicas | `/public/**`, `/api/public/**` | Sin login, acceso solo mediante token válido |

Medidas generales:

- Contraseñas con BCrypt.
- Autorización por roles.
- Aislamiento de datos entre empresas.
- Tokens de enlace aleatorios y seguros, con caducidad, guardados como hash.
- Los formularios públicos también llevan token CSRF.
- Thymeleaf escapa el HTML por defecto (protección frente a XSS): no se usa `th:utext` con datos de usuario.
- Validación de todos los datos de entrada.
- Credenciales de base de datos y clave JWT en variables de entorno.
- HTTPS en el despliegue.
- Se tienen en cuenta los principios del RGPD.

## Puesta en marcha

### Requisitos

- Java 21
- Docker (para PostgreSQL y para las pruebas)
- Git

Maven no hace falta instalarlo: el proyecto incluye el wrapper (`mvnw`).

### 1. Clonar el repositorio

```bash
git clone https://github.com/INFANTA-DWES/jln-hire.git
cd jln-hire
```

### 2. Configurar variables de entorno

| Variable | Descripción | Ejemplo |
|---|---|---|
| `JWT_SECRET` | Clave para firmar los JWT | *(cadena larga y aleatoria)* |
| `JWT_EXPIRATION_MINUTES` | Duración del token | `60` |
| `APP_LINK_EXPIRATION_HOURS` | Caducidad de los enlaces de candidato | `72` |

> Estas variables **todavía no se leen** en `application.properties`: se añadirán cuando se implemente la seguridad.

La base de datos de desarrollo se levanta con `compose.yaml` y Spring Boot la conecta automáticamente, así que no hace falta configurar la conexión en local. Para otros entornos se usarán `DB_URL`, `DB_USER` y `DB_PASSWORD` (no subir nunca contraseñas reales al repositorio).

El `compose.yaml` publica PostgreSQL en un **puerto aleatorio** del equipo. Si quieres conectarte con una herramienta externa (DBeaver, IntelliJ), consulta el puerto con `docker compose ps`.

### 3. Ejecutar la aplicación

Con Docker en marcha:

```bash
./mvnw spring-boot:run
```

Spring Boot arranca PostgreSQL con `compose.yaml` y Hibernate crea o actualiza las tablas a partir de las entidades (`spring.jpa.hibernate.ddl-auto=update`). En Windows se usa `mvnw.cmd`.

Si en Linux o macOS aparece `Permission denied`, falta el permiso de ejecución del wrapper: `chmod +x mvnw` (o ejecutar `sh mvnw spring-boot:run`).

Una vez arrancada:

- Aplicación web: `http://localhost:8080`
- API: `http://localhost:8080/api`

## Pruebas

```bash
./mvnw test
```

Las pruebas de integración usan Testcontainers, por lo que **Docker debe estar en marcha**.

Se prueban:

- Servicios (unitarias, con Mockito).
- Repositorios.
- Controladores de la API (MockMvc).
- Controladores web (MockMvc: nombre de la vista, atributos del modelo, redirecciones y errores de validación).
- Integración.
- Autenticación y autorización (vistas y API).
- Reglas de negocio de disponibilidades y entrevistas.

## Documentación de la API

Con la aplicación en marcha:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI (JSON): `http://localhost:8080/v3/api-docs`

También habrá una colección de Postman en `docs/postman/`.

## Flujo de trabajo del equipo

El trabajo se organiza con **Issues** de GitHub. Nadie tiene módulos exclusivos.

1. Se crea una Issue con descripción y criterios de aceptación.
2. Una persona del equipo se la asigna.
3. Crea una rama `feature/<n>-<nombre>` desde `dev`.
4. Desarrolla y prueba la funcionalidad (capa de servicio, API y vista cuando corresponda).
5. Abre una Pull Request hacia `dev`.
6. Otra persona del equipo la revisa.
7. Se corrige lo que haga falta y se integra.

### Ramas

| Rama | Uso |
|---|---|
| `main` | Versión estable |
| `dev` | Integración |
| `feature/*` | Desarrollo de cada Issue |

### Commits

Se usan prefijos: `feat:`, `fix:`, `docs:`, `test:`, `refactor:`.

```bash
git switch dev
git pull origin dev
git switch -c feature/12-register-company
git add .
git commit -m "feat: implement company registration"
git push -u origin feature/12-register-company
```

### Qué se revisa en una Pull Request

- Que funciona.
- Calidad y legibilidad del código.
- Convenciones y separación de capas (sin lógica de negocio en los controladores).
- Seguridad y validaciones.
- Que las plantillas no reciben entidades.
- Pruebas.

### Tablero (GitHub Projects)

`Backlog` → `To do` → `In progress` → `Testing` → `In review` → `Done`

Etiquetas: `backend`, `views`, `security`, `database`, `testing`, `documentation`, `bug`, `enhancement`, `priority: high | medium | low`.

## Planificación

Entrega prevista: **marzo de 2027**.

| Periodo | Objetivos |
|---|---|
| Diciembre | Definición, arquitectura, base de datos, repositorio y layout base de Thymeleaf |
| Enero | Autenticación, empresas, ofertas y candidatos (servicios, API y vistas) |
| 1ª quincena de febrero | Disponibilidades, entrevistas, reglas de negocio y vistas públicas del candidato |
| 2ª quincena de febrero | Panel de estadísticas, paginación, filtros, documentación y pruebas |
| Marzo | Integración final, correcciones y entrega |

**Objetivo:** MVP funcional antes de marzo. El último periodo se dedica a calidad y entrega.

## Más allá del MVP

Ideas para el futuro:

- Notificaciones por correo (Spring Mail) con el enlace del candidato.
- Gestión de entrevistadores y sus calendarios.
- Integración con Google Calendar y Outlook.
- Enlaces de videoconferencia (Meet, Zoom, Teams).
- Entrevistas grupales.
- Evaluación de candidatos tras la entrevista.
- Historial de procesos de selección.
- Estadísticas avanzadas.
- Gestión de documentos (currículums).
- Comunicación empresa–candidato.
- Vistas en varios idiomas (internacionalización con `messages.properties`).

## Equipo

Proyecto desarrollado por tres personas para la asignatura **Servidor Web**.

| Nombre | GitHub |
|----------------|---|
| Julian Lopez | [julian9805](https://github.com/julian9805) |
| Laura Mongua | *(pendiente)* |
| Natalia Viñé | *(pendiente)* |

## Licencia

Distribuido bajo la licencia [MIT](LICENSE).
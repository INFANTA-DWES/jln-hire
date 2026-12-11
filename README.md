# JLN HIRE

> API REST para gestionar ofertas de empleo, candidatos y la planificación de entrevistas laborales.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![Estado](https://img.shields.io/badge/estado-en%20desarrollo-yellow)

## Índice

1. [¿Qué es JLN HIRE?](#qué-es-jln-hire)
2. [Problema que resuelve](#problema-que-resuelve)
3. [Cómo funciona](#cómo-funciona)
4. [Funcionalidades del MVP](#funcionalidades-del-mvp)
5. [Tecnologías](#tecnologías)
6. [Arquitectura](#arquitectura)
7. [Modelo de datos](#modelo-de-datos)
8. [Endpoints principales](#endpoints-principales)
9. [Seguridad](#seguridad)
10. [Puesta en marcha](#puesta-en-marcha)
11. [Pruebas](#pruebas)
12. [Documentación de la API](#documentación-de-la-api)
13. [Flujo de trabajo del equipo](#flujo-de-trabajo-del-equipo)
14. [Planificación](#planificación)
15. [Más allá del MVP](#más-allá-del-mvp)
16. [Equipo](#equipo)

---

## ¿Qué es JLN HIRE?

JLN HIRE es un **backend** (API REST) para empresas que hacen procesos de selección.

Permite centralizar tres cosas:

- Las **ofertas** de empleo.
- Los **candidatos** y sus candidaturas.
- La **planificación de entrevistas**.

La función principal es la **gestión de disponibilidad**. La empresa envía un enlace único al candidato. El candidato marca cuándo puede hacer la entrevista. La empresa propone una fecha y el candidato la confirma o la rechaza.

> **Alcance:** solo backend. No hay interfaz gráfica. Todo se prueba con Swagger UI o Postman.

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
| Privado | Empresas | Registro, login y token JWT |
| Público controlado | Candidatos | Enlace único con token seguro y caducidad |

Los candidatos **no necesitan cuenta**.

### Flujo completo

```text
Empresa → Oferta → Candidato → Candidatura → Disponibilidad → Propuesta → Confirmación → Entrevista
```

1. La empresa se registra.
2. Crea una oferta de empleo.
3. Registra candidatos.
4. Asocia candidatos a la oferta (se crea una *candidatura*).
5. Genera un enlace de disponibilidad por candidatura.
6. El candidato indica sus franjas horarias.
7. La empresa consulta las disponibilidades.
8. La empresa propone fecha y hora.
9. El candidato acepta o rechaza.
10. La entrevista queda registrada con su estado.

## Funcionalidades del MVP

### 1. Autenticación y usuarios

- Registro de empresas e inicio de sesión.
- Perfil básico de empresa.
- Contraseñas con BCrypt.
- Autenticación stateless con JWT.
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
- La fecha debe estar dentro de la disponibilidad del candidato.
- No puede haber conflictos de horario con el mismo entrevistador.

### 6. Estadísticas

- Ofertas activas.
- Total de candidatos y candidaturas.
- Entrevistas pendientes, confirmadas y realizadas.
- Próximas entrevistas.

### Mejoras técnicas incluidas

- Paginación (`Pageable`).
- Búsqueda y filtros.
- Validaciones con Jakarta Bean Validation.
- Gestión centralizada de errores (`@RestControllerAdvice`).
- Transacciones con `@Transactional`.
- Migraciones de base de datos con Flyway.

## Tecnologías

| Tecnología | Uso |
|---|---|
| Java | Lenguaje principal |
| Spring Boot | Framework backend |
| Spring Web | API REST |
| Spring Security + JWT | Autenticación y autorización |
| Spring Data JPA + Hibernate | Persistencia |
| PostgreSQL | Base de datos |
| Flyway | Migraciones |
| Jakarta Validation | Validaciones |
| Springdoc OpenAPI | Documentación (Swagger UI) |
| JUnit 5, Mockito, MockMvc | Pruebas |
| Maven | Dependencias y build |
| Git + GitHub | Control de versiones y colaboración |
| Postman | Pruebas manuales |
| Docker | Entorno reproducible |

## Arquitectura

Backend **monolítico por capas**. No usa microservicios: el tamaño del proyecto no lo justifica.

| Capa | Responsabilidad |
|---|---|
| `controller` | Recibe peticiones HTTP y devuelve respuestas |
| `service` | Reglas de negocio |
| `repository` | Acceso a PostgreSQL |
| `entity` | Entidades persistidas |
| `dto` | Objetos de entrada y salida de la API |
| `mapper` | Conversión entidad ↔ DTO |
| `config` | Configuración general |
| `security` | Autenticación y autorización |
| `exception` | Excepciones y manejo centralizado de errores |

### Estructura del proyecto

```text
backend/
└── src/
    ├── main/
    │   ├── java/com/jlnhire/
    │   │   ├── config/
    │   │   ├── controller/
    │   │   ├── dto/
    │   │   ├── entity/
    │   │   ├── exception/
    │   │   ├── mapper/
    │   │   ├── repository/
    │   │   ├── security/
    │   │   ├── service/
    │   │   └── JlnHireApplication.java
    │   └── resources/
    │       ├── application.yml
    │       └── db/migration/
    └── test/
```

## Modelo de datos

```mermaid
erDiagram
    COMPANY ||--o{ USER : has
    COMPANY ||--o{ OFFER : publishes
    COMPANY ||--o{ CANDIDATE : manages
    OFFER ||--o{ APPLICATION : receives
    CANDIDATE ||--o{ APPLICATION : submits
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
| `Availability` | Franja horaria indicada por el candidato |
| `Interview` | Fecha, hora, estado y entrevistador |

> El modelo es inicial y puede cambiar según las decisiones del equipo.

## Endpoints principales

Las rutas definitivas se acuerdan en equipo. Resumen actual:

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
GET /api/offers?page=0&size=10
GET /api/interviews?status=CONFIRMED
```

### Convenciones

- Todo en JSON.
- Códigos HTTP apropiados (`400`, `401`, `403`, `404`, `409`, `500`).
- Se usan DTO: las entidades nunca se exponen.
- Nombres en inglés para rutas, clases y atributos.
- Los endpoints privados exigen autenticación.
- Los endpoints públicos tienen permisos limitados.

Formato de error:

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

- Contraseñas con BCrypt.
- Autenticación con JWT.
- Autorización por roles.
- Aislamiento de datos entre empresas.
- Tokens de enlace aleatorios y seguros, con caducidad.
- Validación de todos los datos de entrada.
- Credenciales de base de datos en variables de entorno.
- HTTPS en el despliegue.
- Se tienen en cuenta los principios del RGPD.

## Puesta en marcha

### Requisitos

- Java 21
- Maven 3.9+
- PostgreSQL 16 (o Docker)
- Git

### 1. Clonar el repositorio

```bash
git clone https://github.com/<organizacion>/jln-hire.git
cd jln-hire/backend
```

### 2. Configurar variables de entorno

| Variable | Descripción | Ejemplo |
|---|---|---|
| `DB_URL` | URL de PostgreSQL | `jdbc:postgresql://localhost:5432/jlnhire` |
| `DB_USER` | Usuario de la base de datos | `jlnhire` |
| `DB_PASSWORD` | Contraseña | *(no subir al repositorio)* |
| `JWT_SECRET` | Clave para firmar los JWT | *(cadena larga y aleatoria)* |
| `JWT_EXPIRATION_MINUTES` | Duración del token | `60` |

### 3. Arrancar la base de datos (opción Docker)

```bash
docker run --name jlnhire-db \
  -e POSTGRES_DB=jlnhire \
  -e POSTGRES_USER=jlnhire \
  -e POSTGRES_PASSWORD=<tu-contraseña> \
  -p 5432:5432 -d postgres:16
```

Flyway crea las tablas al arrancar la aplicación.

### 4. Ejecutar la aplicación

```bash
mvn spring-boot:run
```

La API queda en `http://localhost:8080`.

## Pruebas

```bash
mvn test
```

Se prueban:

- Servicios (unitarias, con Mockito).
- Repositorios.
- Controladores (MockMvc).
- Integración.
- Autenticación y autorización.
- Reglas de negocio de disponibilidades y entrevistas.

## Documentación de la API

Con la aplicación en marcha:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI (JSON): `http://localhost:8080/v3/api-docs`

También habrá una colección de Postman en `docs/postman/`.

## Flujo de trabajo del equipo

El trabajo se organiza con **Issues** de GitHub. Nadie tiene módulos exclusivos.

1. Se crea una Issue con descripción y criterios de aceptación.
2. Una integrante se la asigna.
3. Crea una rama `feature/<n>-<nombre>` desde `develop`.
4. Desarrolla y prueba la funcionalidad.
5. Abre una Pull Request hacia `develop`.
6. Otra compañera la revisa.
7. Se corrige lo que haga falta y se integra.

### Ramas

| Rama | Uso |
|---|---|
| `main` | Versión estable |
| `develop` | Integración |
| `feature/*` | Desarrollo de cada Issue |

### Commits

Se usan prefijos: `feat:`, `fix:`, `docs:`, `test:`, `refactor:`.

```bash
git switch develop
git pull origin develop
git switch -c feature/12-register-company
git add .
git commit -m "feat: implement company registration"
git push -u origin feature/12-register-company
```

### Qué se revisa en una Pull Request

- Que funciona.
- Calidad y legibilidad del código.
- Convenciones y separación de responsabilidades.
- Seguridad y validaciones.
- Pruebas.

### Tablero (GitHub Projects)

`Backlog` → `To do` → `In progress` → `Testing` → `In review` → `Done`

Etiquetas: `backend`, `security`, `database`, `testing`, `documentation`, `bug`, `enhancement`, `priority: high | medium | low`.

## Planificación

Entrega prevista: **marzo de 2027**.

| Periodo | Objetivos |
|---|---|
| Diciembre | Definición, arquitectura, base de datos y repositorio |
| Enero | Autenticación, empresas, ofertas y candidatos |
| 1ª quincena de febrero | Disponibilidades, entrevistas y reglas de negocio |
| 2ª quincena de febrero | Paginación, filtros, documentación y pruebas |
| Marzo | Integración final, correcciones y entrega |

**Objetivo:** MVP funcional antes de marzo. El último periodo se dedica a calidad y entrega.

## Más allá del MVP

Ideas para el futuro:

- Notificaciones por correo (Spring Mail).
- Gestión de entrevistadores y sus calendarios.
- Integración con Google Calendar y Outlook.
- Enlaces de videoconferencia (Meet, Zoom, Teams).
- Entrevistas grupales.
- Evaluación de candidatos tras la entrevista.
- Historial de procesos de selección.
- Estadísticas avanzadas.
- Gestión de documentos (currículums).
- Comunicación empresa–candidato.

## Equipo

Proyecto desarrollado por tres desarrolladoras para la asignatura **Servidor Web**.

| Nombre         | GitHub |
|----------------|---|
| *Julian Lopez* | *(pendiente)* |
| *Laura Mongua* | *(pendiente)* |
| *Natalia Viñé* | *(pendiente)* |

## Licencia

*(pendiente de definir)*

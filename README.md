# ThesisOS Backend

Plataforma de gestión de tesis con inteligencia artificial. Backend construido con Spring Boot 3.2 + MySQL + Flyway.

## Stack Tecnológico

| Capa | Tecnología |
|------|-----------|
| Lenguaje | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Base de datos | MySQL 8+ (XAMPP) |
| Migraciones | Flyway |
| ORM | Spring Data JPA / Hibernate |
| Seguridad | JWT (jjwt 0.11.5) + Spring Security |
| Cache | Caffeine |
| Documentación API | SpringDoc OpenAPI (Swagger) |
| Rate Limiting | Bucket4j |
| IA | Anthropic Claude API (WebClient) |
| PDF | Apache PDFBox 3.0 |
| Build | Maven |

## Requisitos

- Java 17+
- MySQL 8+ (XAMPP recomendado)
- Maven 3.8+

## Instalación Rápida

```bash
# 1. Clonar / descomprimir
cd thesisOS-backend

# 2. Crear base de datos en MySQL
mysql -u root -e "CREATE DATABASE thesisos CHARACTER SET utf8mb4;"

# 3. Configurar (opcional - por defecto root sin pass)
#    Editar src/main/resources/application.yml si tu MySQL tiene contraseña

# 4. Compilar y ejecutar
mvn spring-boot:run
```

La API arranca en `http://localhost:8080`.

## Base de Datos — 16 Tablas

```
users                    Usuarios del sistema
├── refresh_tokens       Tokens JWT refresh

projects                 Proyectos de tesis
├── documents            PDFs subidos
│   └── document_versions    Historial de versiones
├── citations            Citas/referencias generadas
├── ai_conversations     Historial de chat con IA
├── thesis_outline       Esquema y capítulos
├── research_questions   Preguntas, hipótesis, objetivos
├── bibliography_entries Biblioteca estructurada
├── annotations          Notas sobre PDFs
├── collaborators        Asesores y co-autores
├── tags / project_tags  Etiquetas (M:N)
├── milestones           Hitos y fechas
└── activity_logs        Auditoría de cambios
```

Todas las tablas principales tienen **soft delete** (`deleted_at`), **timestamps** (`created_at`, `updated_at`) e **índices FULLTEXT** para búsqueda.

## Endpoints

### Auth (`/api/auth`)
| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/register` | Registro de usuario |
| POST | `/login` | Login (devuelve access + refresh token) |
| POST | `/refresh` | Renovar access token |

### Projects (`/api/projects`)
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/` | Lista paginada (page, size) |
| POST | `/` | Crear proyecto |
| GET | `/{id}` | Detalle |
| PUT | `/{id}` | Actualizar |
| DELETE | `/{id}` | Soft delete |

### Documents
| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/api/projects/{id}/documents` | Subir PDF |
| GET | `/api/projects/{id}/documents` | Listar PDFs |
| GET | `/api/documents/{id}/versions` | Versiones del PDF |
| DELETE | `/api/documents/{id}` | Soft delete |

### Citations (`/api/projects/{id}/citations`)
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/` | Listar citas |
| POST | `/` | Crear cita |
| DELETE | `/{id}` | Soft delete |

### IA
| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/api/projects/{id}/ai/chat` | Chat contextual con IA |
| POST | `/api/documents/{id}/ai/summary` | Resumir PDF |
| POST | `/api/projects/{id}/ai/suggest-citations` | IA sugiere citas |

### Tesis
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET/POST/PUT/DELETE | `/api/projects/{id}/outline` | Esquema de capítulos |
| GET/POST/PUT/DELETE | `/api/projects/{id}/questions` | Preguntas/hipótesis/objetivos |
| GET/POST/PUT/DELETE | `/api/projects/{id}/bibliography` | Biblioteca |
| GET/POST/DELETE | `/api/projects/{id}/collaborators` | Colaboradores |
| GET/POST/DELETE | `/api/projects/{id}/tags` | Tags + asignar/desasignar |
| GET/POST/PUT/DELETE | `/api/projects/{id}/milestones` | Hitos |
| GET | `/api/projects/{id}/activity` | Registro de actividad |
| GET/POST | `/api/search?q=...` | Búsqueda FULLTEXT |

### Documentos — Anotaciones
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET/POST | `/api/documents/{id}/annotations` | Notas sobre el PDF |
| DELETE | `/api/annotations/{id}` | Eliminar anotación |

## Seguridad

- **JWT** con access token (15 min) y refresh token (30 días)
- **Rate limiting**: 100 requests/min por token o IP (Bucket4j)
- **CORS** configurable (por defecto localhost:5173, localhost:3000)
- **Soft delete** en todas las entidades principales

## Características de Robustez

- ✅ Caché con Caffeine (500 entradas, expire 10 min)
- ✅ Procesamiento asíncrono de PDFs (@Async)
- ✅ Reintentos automáticos en llamadas a IA (@Retryable, 3 intentos)
- ✅ Logging estructurado con SLF4J + MDC
- ✅ Auditoría con Spring Data JPA Auditing
- ✅ Health checks en `/actuator/health`
- ✅ Documentación Swagger en `/swagger-ui.html`
- ✅ Perfiles dev/prod con configuraciones diferenciadas
- ✅ Pool de conexiones HikariCP optimizado
- ✅ Timeouts configurados en WebClient y uploads

## Variables de Entorno

| Variable | Defecto | Descripción |
|----------|---------|-------------|
| `MYSQL_PASSWORD` | (vacío) | Contraseña MySQL |
| `JWT_SECRET` | Valor por defecto | Secreto para firmar JWT (min 256 bits) |
| `ANTHROPIC_API_KEY` | sk-ant-demo-key | API key de Anthropic Claude |

## Perfiles

- **dev** (defecto): SQL logueado, debug, console logging
- **prod**: Pool de 200 threads, file logging, solo INFO

```bash
# Dev (defecto)
mvn spring-boot:run

# Producción
mvn spring-boot:run -Dspring.profiles.active=prod
```

## Licencia

MIT

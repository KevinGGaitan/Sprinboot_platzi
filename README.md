# Platzi Play · Spring Boot

API REST para gestionar un catálogo de películas y generar recomendaciones con inteligencia artificial a partir de los títulos disponibles en la base de datos.

Proyecto educativo en Java, organizado por capas, con PostgreSQL, MapStruct, LangChain4j, documentación OpenAPI y despliegue mediante Docker en Render.

## Contenido

- [Tecnologías](#tecnologías)
- [Arquitectura](#arquitectura)
- [Ejecución local](#ejecución-local)
- [Configuración](#configuración)
- [API y Swagger](#api-y-swagger)
- [Pruebas y compilación](#pruebas-y-compilación)
- [Docker](#docker)
- [Despliegue en Render](#despliegue-en-render)
- [Resolución de problemas](#resolución-de-problemas)
- [Seguridad y próximos pasos](#seguridad-y-próximos-pasos)

## Tecnologías

| Componente | Tecnología / versión declarada |
| --- | --- |
| Lenguaje | Java 21 |
| Framework | Spring Boot 4.2.0 |
| API HTTP | Spring Web MVC |
| Persistencia | Spring Data JPA / Hibernate |
| Base de datos | PostgreSQL |
| Mapeo | MapStruct 1.6.3 |
| Validación | Jakarta Validation / Spring Boot Validation |
| IA | LangChain4j starters 1.24.1-beta34, API compatible con OpenAI |
| Modelo local predeterminado | Ollama: `llama3.2:3b` |
| Documentación | springdoc-openapi 3.2.1 / Swagger UI |
| Pruebas | JUnit Jupiter, Mockito, Spring Boot Test, H2 |
| Construcción | Gradle Wrapper |
| Contenedores | Docker multietapa, Eclipse Temurin 21 |
| Plataforma de despliegue | Render Web Service + Render PostgreSQL |

## Arquitectura

Separación por capas con una interfaz de repositorio en el dominio y su implementación en persistencia. No hay frontend en este repositorio.

```mermaid
flowchart TD
    Client[Cliente HTTP / Swagger] --> Controller[MovieController]
    Controller --> Service[MovieService]
    Service --> Port[MovieRepository · interfaz]
    Port --> Adapter[MovieEntityRepository]
    Adapter --> Mapper[MovieMapper · MapStruct]
    Adapter --> Crud[CrudMovieEntity · Spring Data JPA]
    Crud --> DB[(PostgreSQL)]
    Controller --> AI[PlatziPlayAiService · LangChain4j]
    AI <--> LLM[Modelo compatible con OpenAI]
    AI --> Tool[Tool: MovieService.getAll]
    Tool --> Service
```

### Responsabilidades

- **`web`**: endpoints REST, validación de solicitudes y traducción de excepciones a respuestas HTTP.
- **`domain`**: DTOs, géneros, servicios, excepciones de negocio e interfaz `MovieRepository`.
- **`persistence`**: entidad JPA, acceso a PostgreSQL y adaptación entre entidad y DTO.
- **`config`**: manejadores explícitos de errores de herramientas de IA.

```text
src/main/java/com/platzi/play/
├── config/                  # Configuración de LangChain4j
├── domain/
│   ├── dto/                 # MovieDto, UpdateMovieDto, SuggestRequestDto
│   ├── exception/           # Errores del dominio
│   ├── repository/          # Contrato MovieRepository
│   └── service/             # MovieService y PlatziPlayAiService
├── persistence/
│   ├── crud/                # Repositorio Spring Data
│   ├── entity/              # MovieEntity
│   └── mapper/              # MovieMapper, GenreMapper, StateMapper
└── web/
    ├── controller/          # API REST
    └── exception/           # RestExceptionHadler y respuesta Error
```

### Modelo de datos y mapeo

La tabla `platzi_play_peliculas` almacena ID autogenerado, título único, duración, género, fecha de estreno, clasificación y estado.

La API utiliza nombres en inglés y géneros `ACTION`, `COMEDY`, `DRAMA`, `ANIMATED`, `HORROR`, `SCI_FI`. Los mappers convierten al formato de persistencia. En particular, `state: true` se guarda como `"D"` y `state: false` como `"N"`.

`MovieMapper.updateEntity()` modifica la entidad existente e ignora campos nulos del DTO de actualización. `spring.jpa.open-in-view=false` evita mantener la sesión JPA abierta durante la generación de la respuesta web.

### Flujo de recomendaciones

`POST /movies/suggest` envía las preferencias a `PlatziPlayAiService`. El modelo puede solicitar la herramienta de consulta del catálogo (`MovieService.getAll()`). Las instrucciones limitan las recomendaciones a tres películas existentes; esta restricción depende del comportamiento del modelo, no de una validación posterior de la respuesta.

Los errores de argumentos de herramientas pueden regresar al modelo para que los corrija. Los errores internos de ejecución hacen fallar la invocación salvo que se marquen explícitamente como seguros mediante `ToolErrorVisibleToLlm`.

## Ejecución local

### Requisitos

- JDK 21 y `JAVA_HOME` configurado.
- Docker con Docker Compose, o una instancia PostgreSQL propia.
- Ollama instalado si se usan los endpoints de IA con la configuración local.
- No es necesario instalar Gradle: se incluye el Wrapper.

### 1. Clonar

```bash
git clone https://github.com/KevinGGaitan/Sprinboot_platzi.git
cd Sprinboot_platzi
```

Si el repositorio es privado, primero autentícate con una cuenta autorizada.

### 2. Iniciar PostgreSQL

```bash
docker compose up -d
```

El Compose incluye una base local `platzi_play_db`, usuario `kevin`, puerto `5432` y una contraseña de desarrollo `local-dev-only`. **No uses esos valores en producción.** Una base ya inicializada conserva sus credenciales originales: configura `SPRING_DATASOURCE_PASSWORD` si tu volumen utiliza otra contraseña; no borres el volumen para solucionar este problema.

El Compose actual utiliza `postgres:latest`. Antes de depender de él para datos importantes, fija una versión y revisa que la ruta de su volumen corresponda al directorio de datos de esa versión de PostgreSQL.

### 3. Preparar Ollama (para IA)

```bash
ollama pull llama3.2:3b
```

Ollama debe estar en ejecución en `http://localhost:11434`. El modelo utilizado debe soportar llamadas a herramientas; su calidad y compatibilidad afectan las recomendaciones.

### 4. Arrancar la API

Windows / PowerShell:

```powershell
.\gradlew.bat bootRun
```

Linux / macOS:

```bash
chmod +x gradlew
./gradlew bootRun
```

El perfil predeterminado es `dev`. La API estará en `http://localhost:8090/platzi-play/api`.

## Configuración

Se conservan únicamente los perfiles de la aplicación `dev` y `prod`, además del perfil `test` para pruebas. Docker selecciona **`prod`** mediante `SPRING_PROFILES_ACTIVE=prod`.

| Variable | Desarrollo | Producción |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | `dev` por defecto | `prod` (incluido en Docker) |
| `PORT` | El perfil dev usa 8090 | Puerto HTTP; 8080 si no se define |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/platzi_play_db` | Obligatoria, URL **JDBC** de PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | `kevin` | Obligatoria |
| `SPRING_DATASOURCE_PASSWORD` | Contraseña local de desarrollo | Obligatoria, definir como secreto |
| `AI_BASE_URL` | `http://localhost:11434/v1` | Obligatoria; proveedor accesible desde la aplicación |
| `AI_API_KEY` | `ollama` (valor local sin privilegios) | Obligatoria, definir como secreto |
| `AI_MODEL_NAME` | `llama3.2:3b` | Configurar el modelo de tu proveedor, con soporte de herramientas |
| `JAVA_OPTS` | No aplicado por Gradle | Opciones de JVM en el Dockerfile |

Spring lee las variables del entorno. **No carga automáticamente un archivo `.env`** al ejecutar `java -jar` o `bootRun`. Docker Compose y `docker run --env-file` sí pueden utilizar ese tipo de archivo.

### Inicialización de PostgreSQL

Los perfiles `dev` y `prod` utilizan:

```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.defer-datasource-initialization=true
spring.sql.init.mode=always
```

Hibernate prepara el esquema antes de ejecutar `src/main/resources/data.sql`. Ese script inserta diez películas y usa `ON CONFLICT (titulo) DO NOTHING` para no duplicar los títulos existentes. El usuario de la base necesita permisos para crear/alterar tablas e insertar datos.

Esta estrategia es útil para el proyecto educativo; en una producción real se recomienda sustituir `ddl-auto=update` por migraciones versionadas con Flyway o Liquibase.

## API y Swagger

Todas las rutas se suman a `/platzi-play/api`.

| Método | Ruta | Función | Respuesta principal |
| --- | --- | --- | --- |
| GET | `/movies` | Consultar catálogo | 200; 204 si está vacío |
| GET | `/movies/{id}` | Consultar película | 200 / 404 |
| POST | `/movies` | Crear película | 201 / 400 |
| PUT | `/movies/{id}` | Actualizar película; conserva campos nulos | 200 / 404 / 400 |
| DELETE | `/movies/{id}` | Eliminar película | 200 / 404 |
| POST | `/movies/suggest` | Recomendaciones con IA | 200, texto |
| GET | `/hello` | Saludo generado con IA | 200, texto |

**Documentación local:**

- Swagger UI: `http://localhost:8090/platzi-play/api/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8090/platzi-play/api/v3/api-docs`

En producción sustituye host y puerto por los de tu servicio.

### Crear una película

```http
POST /platzi-play/api/movies
Content-Type: application/json
```

```json
{
  "title": "The Matrix",
  "duration": 136,
  "genre": "SCI_FI",
  "releaseDate": "1999-03-31",
  "rating": 4.8,
  "state": true
}
```

El ID se genera en la base de datos. Envía los campos de la entidad necesarios para crear una película válida. Entre las validaciones implementadas están título no vacío, género obligatorio, duración mínima de 1 cuando se proporciona, fecha no futura y clasificación entre 0 y 5.

### Actualizar

```http
PUT /platzi-play/api/movies/1
Content-Type: application/json
```

```json
{
  "title": "Shrek",
  "rating": 4.5,
  "state": true
}
```

### Solicitar recomendaciones

```http
POST /platzi-play/api/movies/suggest
Content-Type: application/json
```

```json
{
  "userPreferences": "Me gustan las películas animadas para ver en familia"
}
```

### Manejo de errores

`RestExceptionHadler` devuelve 400 para títulos duplicados y errores de validación, 404 para excepciones de película inexistente y 500 con un mensaje genérico para excepciones no previstas. Las respuestas de validación contienen una lista de errores por campo. La consulta por ID inexistente devuelve 404 sin cuerpo.

## Pruebas y compilación

En Windows:

```powershell
.\gradlew.bat test bootJar
```

En Linux/macOS:

```bash
./gradlew test bootJar
```

- JAR ejecutable: **`build/libs/platzy_play.jar`**.
- Reporte de pruebas: `build/reports/tests/test/index.html`.
- Las pruebas actuales verifican el arranque del contexto, la configuración de JPA y los manejadores de errores de herramientas.
- El perfil `test` utiliza H2, desactiva Docker Compose y no ejecuta el script de datos de PostgreSQL.
- Estas pruebas no acreditan una conexión real a Render ni prueban respuestas de un proveedor de IA.

Para ejecutar el JAR con producción, exporta primero las variables obligatorias y utiliza:

```bash
java -jar build/libs/platzy_play.jar --spring.profiles.active=prod
```

## Docker

El Dockerfile compila el proyecto con JDK 21 y copia el JAR a una imagen JRE 21, ejecutándolo con un usuario sin privilegios. El nombre dentro del contenedor es `platzi_play.jar`; el artefacto de Gradle se llama `platzy_play.jar`.

```bash
docker build -t platzi-play .
docker run --rm --name platzi-play -p 8080:8080 --env-file .env.prod platzi-play
```

Crea `.env.prod` **solo en tu equipo** con las variables de producción indicadas arriba. Está excluido de Git y del contexto Docker. No incluyas comillas alrededor de los valores del archivo utilizado por `docker run --env-file`.

Las variables del contenedor pueden sobrescribir la configuración. `localhost` dentro del contenedor se refiere al propio contenedor, no a tu PC. Para pruebas locales con Docker Desktop puedes utilizar `host.docker.internal` cuando necesites acceder a servicios del host. Un hostname interno de Render no es accesible desde tu PC.

El Dockerfile omite las pruebas durante su construcción: ejecuta `gradlew test` antes de desplegar.

## Despliegue en Render

### 1. PostgreSQL

1. Crea o selecciona una instancia Render PostgreSQL.
2. Para un Web Service en la misma red/región, utiliza el **hostname interno** mostrado por Render.
3. Para el JAR ejecutado desde tu PC utiliza el **hostname externo** y la configuración TLS indicada por Render.
4. Construye una URL JDBC: `jdbc:postgresql://HOST:5432/NOMBRE_BASE`. No pegues una URL `postgresql://usuario:clave@...` directamente como URL JDBC; configura usuario y contraseña por separado. Para acceso externo, utiliza `?sslmode=require` cuando corresponda a tu configuración de Render.

### 2. Web Service

1. Conecta este repositorio a Render; autoriza el acceso si es privado.
2. Crea un **Web Service** con runtime **Docker**.
3. Selecciona la rama `main`, directorio raíz del proyecto y Dockerfile `./Dockerfile`.
4. No necesitas definir un comando Java adicional: la imagen incluye el punto de entrada.

### 3. Variables de entorno

Configura en Render, sin almacenarlas en GitHub:

```text
SPRING_PROFILES_ACTIVE=prod
SPRING_DATASOURCE_URL=jdbc:postgresql://HOST_INTERNO:5432/NOMBRE_BASE
SPRING_DATASOURCE_USERNAME=USUARIO_DE_RENDER
SPRING_DATASOURCE_PASSWORD=CONTRASEÑA_DE_RENDER
AI_BASE_URL=https://TU_PROVEEDOR_COMPATIBLE/v1
AI_API_KEY=CLAVE_DEL_PROVEEDOR
AI_MODEL_NAME=MODELO_CON_SOPORTE_DE_HERRAMIENTAS
```

Los valores anteriores son marcadores de posición, no credenciales utilizables. Render puede proporcionar `PORT`; la aplicación lo respeta y utiliza 8080 como alternativa.

**Ollama local no está disponible desde Render.** Necesitas un proveedor compatible con OpenAI accesible por HTTPS, o una instancia de inferencia desplegada y accesible desde el Web Service.

### 4. Verificar

- Revisa que los logs indiquen perfil `prod` y `Started PlatziPlayApplication`.
- Comprueba `https://TU-SERVICIO.onrender.com/platzi-play/api/movies`.
- Consulta `https://TU-SERVICIO.onrender.com/platzi-play/api/swagger-ui/index.html`.
- Si configuras un health check HTTP, `/platzi-play/api/v3/api-docs` evita depender del modelo de IA y de que el catálogo contenga datos. No sustituye una comprobación completa de dependencias.
- No uses `/hello` como health check: genera una llamada al modelo.

## Resolución de problemas

| Problema | Revisión |
| --- | --- |
| `relation "platzi_play_peliculas" does not exist` al arrancar | Confirma perfil `prod`, JAR reconstruido y `spring.jpa.defer-datasource-initialization=true`; revisa también permisos y posibles fallos DDL previos. |
| `Could not resolve placeholder` | Falta una variable obligatoria en el entorno de producción. |
| Error DNS al usar Render desde tu PC | Usa el hostname externo, no el interno. |
| Conexión PostgreSQL rechazada o autenticación fallida | Revisa URL JDBC, puerto, usuario, contraseña, TLS y restricciones de acceso. |
| Puerto 8080 ocupado | Detén la instancia anterior o define otro `PORT` para producción. |
| IA intenta conectar a `localhost` en la nube | Configura `AI_BASE_URL`, `AI_API_KEY` y `AI_MODEL_NAME` con tu proveedor remoto. |
| El modelo no invoca herramientas | Verifica soporte de function calling del modelo/proveedor. |
| Docker Compose no acepta las nuevas credenciales | Un volumen existente conserva la contraseña inicial; utiliza sus credenciales o realiza una rotación controlada. |

## Seguridad y próximos pasos

- No se implementa autenticación/autorización: **no expongas una instancia con datos sensibles sin añadir protección**. Los endpoints permiten modificar el catálogo.
- Las credenciales se configuran por entorno. Nunca publiques `.env`, claves, contraseñas ni archivos JAR con secretos incrustados.
- Rota las credenciales que se hayan compartido previamente; retirarlas del código no las revoca.
- Los datos del catálogo se envían al proveedor de IA al utilizar la herramienta. Revisa sus políticas antes de almacenar información sensible.
- En desarrollo hay logs detallados de peticiones/respuestas de IA; no los habilites con datos sensibles en producción.
- Pendientes recomendados: migraciones versionadas, pruebas de integración con PostgreSQL real, autenticación, límites de consumo de IA, paginación y observabilidad.

Este repositorio no incluye una licencia de distribución explícita ni implica afiliación oficial con Platzi.

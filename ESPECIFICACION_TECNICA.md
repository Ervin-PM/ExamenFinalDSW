# ESPECIFICACIÓN TÉCNICA COMPLETA
## Sistema de Gestión de Coleccionistas de Láminas

---

## 📋 TABLA DE CONTENIDOS

1. [Descripción General](#descripción-general)
2. [Arquitectura del Proyecto](#arquitectura-del-proyecto)
3. [Modelo de Datos](#modelo-de-datos)
4. [API REST Endpoints](#api-rest-endpoints)
5. [DTOs - Data Transfer Objects](#dtos)
6. [Flujo de Negocio](#flujo-de-negocio)
7. [Manejo de Excepciones](#manejo-de-excepciones)
8. [Configuración](#configuración)
9. [Dependencias Principales](#dependencias-principales)

---

## Descripción General

Sistema web desarrollado con **Spring Boot 3.5.9** que permite a los coleccionistas gestionar sus colecciones de láminas de álbumes de manera eficiente. Proporciona una API REST completa para operaciones CRUD y funcionalidades especiales como identificación de láminas faltantes y repetidas.

### Características Principales
- ✅ Gestión completa de álbumes
- ✅ Gestión de láminas por álbum
- ✅ Cálculo automático de láminas faltantes
- ✅ Cálculo de láminas repetidas
- ✅ Carga masiva de láminas
- ✅ Auditoría automática (timestamps)
- ✅ Manejo robusto de excepciones
- ✅ API RESTful completa

---

## Arquitectura del Proyecto

### Patrón MVC + Service Layer

```
┌─────────────────────────────────────────────────────────────┐
│                    CLIENT (Postman / Frontend)              │
└─────────────────┬───────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────┐
│            REST CONTROLLERS                                  │
│  ├── AlbumController                                        │
│  └── LaminaController                                       │
└─────────────────┬───────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────┐
│            SERVICE LAYER                                     │
│  ├── AlbumService (Lógica de negocio)                      │
│  └── LaminaService (Lógica de negocio)                     │
└─────────────────┬───────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────┐
│            REPOSITORY LAYER (Data Access)                    │
│  ├── AlbumRepository (JPA)                                  │
│  └── LaminaRepository (JPA)                                 │
└─────────────────┬───────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────┐
│            DATABASE (MySQL)                                  │
│  ├── albumes                                                │
│  └── laminas                                                │
└─────────────────────────────────────────────────────────────┘
```

### Componentes Clave

| Componente | Ruta | Propósito |
|-----------|------|----------|
| **Controllers** | `controller/` | Mapean requests HTTP a métodos |
| **Services** | `service/` | Contienen lógica de negocio |
| **Models** | `model/` | Entidades JPA persistidas en BD |
| **Repositories** | `repository/` | Acceso a datos vía Spring Data JPA |
| **DTOs** | `dto/` | Objetos para transferencia de datos |
| **Exceptions** | `exception/` | Manejo centralizado de errores |

---

## Modelo de Datos

### Entidad: ALBUM

**Tabla:** `albumes`

```sql
CREATE TABLE albumes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(500),
    imagen VARCHAR(255),
    fecha_lanzamiento DATETIME,
    tipo_laminas VARCHAR(50),
    total_laminas INT,
    fecha_creacion DATETIME NOT NULL,
    fecha_actualizacion DATETIME
);
```

| Campo | Tipo | Restricciones | Descripción |
|-------|------|---------------|-------------|
| `id` | Long | PK, AI | Identificador único |
| `nombre` | String | NOT NULL, 100 chars | Nombre del álbum |
| `descripcion` | String | 500 chars | Descripción detallada |
| `imagen` | String | 255 chars | URL de imagen |
| `fechaLanzamiento` | LocalDateTime | - | Fecha de lanzamiento |
| `tipoLaminas` | String | 50 chars | Tipo: "Figuritas", "Trading Cards", etc. |
| `totalLaminas` | Integer | - | Total de láminas esperadas |
| `fechaCreacion` | LocalDateTime | NOT NULL | Auditoría - Auto generado |
| `fechaActualizacion` | LocalDateTime | - | Auditoría - Auto actualizado |

### Entidad: LAMINA

**Tabla:** `laminas`

```sql
CREATE TABLE laminas (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    numero INT NOT NULL,
    nombre VARCHAR(255),
    descripcion VARCHAR(500),
    imagen VARCHAR(255),
    cantidad_obtenida INT NOT NULL DEFAULT 0,
    fecha_creacion DATETIME NOT NULL,
    fecha_actualizacion DATETIME,
    album_id BIGINT NOT NULL,
    FOREIGN KEY (album_id) REFERENCES albumes(id) ON DELETE CASCADE,
    UNIQUE KEY unique_album_numero (album_id, numero)
);
```

| Campo | Tipo | Restricciones | Descripción |
|-------|------|---------------|-------------|
| `id` | Long | PK, AI | Identificador único |
| `numero` | Integer | NOT NULL | Número de la lámina |
| `nombre` | String | 255 chars | Nombre/Jugador de la lámina |
| `descripcion` | String | 500 chars | Descripción |
| `imagen` | String | 255 chars | URL de foto |
| `cantidadObtenida` | Integer | NOT NULL, DEFAULT 0 | Veces obtenida |
| `fechaCreacion` | LocalDateTime | NOT NULL | Auditoría |
| `fechaActualizacion` | LocalDateTime | - | Auditoría |
| `album_id` | Long | FK, NOT NULL | Referencia a Album |

### Relaciones

```
Album (1) ──── (N) Lamina
  │
  └─→ OneToMany
      - mappedBy: "album"
      - cascade: ALL
      - orphanRemoval: true
```

---

## API REST Endpoints

### Base URL
```
http://localhost:8080/api
```

### 📌 ALBUM ENDPOINTS

#### 1. Crear Album
```
POST /albums
```
**Request:**
```json
{
  "nombre": "Panini World Cup 2022",
  "descripcion": "Álbum oficial",
  "imagen": "url...",
  "fechaLanzamiento": "2022-10-01T00:00:00",
  "tipoLaminas": "Figuritas",
  "totalLaminas": 670
}
```
**Response (201):** AlbumDTO con ID asignado

#### 2. Obtener Todos
```
GET /albums
```
**Response (200):** List<AlbumDTO>

#### 3. Obtener por ID
```
GET /albums/{id}
```
**Response (200):** AlbumDTO

#### 4. Obtener por Tipo
```
GET /albums/tipo/{tipo}
```
**Response (200):** List<AlbumDTO>

#### 5. Actualizar
```
PUT /albums/{id}
```
**Request:** Campos a actualizar (JSON parcial)  
**Response (200):** AlbumDTO actualizado

#### 6. Eliminar
```
DELETE /albums/{id}
```
**Response (204):** Sin contenido

---

### 📌 LAMINA ENDPOINTS

#### 1. Crear Lámina
```
POST /albums/{albumId}/laminas
```
**Request:**
```json
{
  "numero": 1,
  "nombre": "Messi",
  "descripcion": "Lionel Messi",
  "imagen": "url...",
  "cantidadObtenida": 1
}
```
**Response (201):** LaminaDTO

#### 2. Obtener Láminas del Álbum
```
GET /albums/{albumId}/laminas
```
**Response (200):** List<LaminaDTO>

#### 3. Obtener Lámina por ID
```
GET /albums/{albumId}/laminas/{laminaId}
```
**Response (200):** LaminaDTO

#### 4. Actualizar Lámina
```
PUT /albums/{albumId}/laminas/{laminaId}
```
**Request:** Campos a actualizar  
**Response (200):** LaminaDTO

#### 5. Incrementar Cantidad
```
POST /albums/{albumId}/laminas/{laminaId}/incrementar
```
**Response (200):** LaminaDTO con cantidad incrementada

#### 6. Eliminar Lámina
```
DELETE /albums/{albumId}/laminas/{laminaId}
```
**Response (204):** Sin contenido

#### 7. Obtener Láminas Faltantes ⭐
```
GET /albums/{albumId}/laminas/faltantes
```
**Response (200):** List<LaminaFaltanteDTO>

Lógica:
```
Retorna láminas donde cantidadObtenida = 0
```

#### 8. Obtener Láminas Repetidas ⭐
```
GET /albums/{albumId}/laminas/repetidas
```
**Response (200):** List<LaminaRepetidaDTO>

Lógica:
```
Retorna láminas donde cantidadObtenida > 1
cantidadRepetida = cantidadObtenida - 1
```

#### 9. Cargar Láminas Masivo ⭐
```
POST /albums/{albumId}/laminas/cargar
```
**Request:**
```json
{
  "numeros": [1, 2, 3, 1, 2, 5, 6]
}
```
**Response (200):** "Láminas cargadas exitosamente"

Lógica:
```
Para cada número:
  Si existe: cantidadObtenida++
  Si no existe: crear con cantidadObtenida = 1
```

---

## DTOs

### AlbumDTO
```java
@Data
public class AlbumDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private String imagen;
    private LocalDateTime fechaLanzamiento;
    private String tipoLaminas;
    private Integer totalLaminas;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}
```

### LaminaDTO
```java
@Data
public class LaminaDTO {
    private Long id;
    private Integer numero;
    private String nombre;
    private String descripcion;
    private String imagen;
    private Integer cantidadObtenida;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}
```

### LaminaFaltanteDTO
```java
@Data
public class LaminaFaltanteDTO {
    private Integer numero;
    private String nombre;
    private String descripcion;
}
```

### LaminaRepetidaDTO
```java
@Data
public class LaminaRepetidaDTO {
    private Integer numero;
    private String nombre;
    private Integer cantidadRepetida;
}
```

### CargarLaminasRequestDTO
```java
@Data
public class CargarLaminasRequestDTO {
    private List<Integer> numeros;
}
```

---

## Flujo de Negocio

### Flujo 1: Crear Álbum y Cargar Láminas

```
1. POST /albums
   └─→ Crear nuevo álbum
   └─→ Retorna: Album con ID

2. POST /albums/{id}/laminas/cargar
   ├─→ Verificar que album existe
   ├─→ Para cada número:
   │  ├─→ Si lamina existe: incrementar cantidad
   │  └─→ Si no existe: crear con cantidad=1
   └─→ Retorna: "Cargadas exitosamente"
```

### Flujo 2: Consultar Láminas Faltantes

```
GET /albums/{id}/laminas/faltantes
├─→ Verificar que album existe
├─→ Obtener todas las láminas del album
├─→ Filtrar donde cantidad_obtenida = 0
└─→ Retorna: List<LaminaFaltante>
```

### Flujo 3: Consultar Láminas Repetidas

```
GET /albums/{id}/laminas/repetidas
├─→ Verificar que album existe
├─→ Obtener todas las láminas del album
├─→ Filtrar donde cantidad_obtenida > 1
├─→ Calcular repetidas = cantidad_obtenida - 1
└─→ Retorna: List<LaminaRepetida>
```

---

## Manejo de Excepciones

### GlobalExceptionHandler

Centraliza el manejo de excepciones y retorna respuestas consistentes.

#### Tipos de Excepciones

| Excepción | HTTP | Mensaje |
|-----------|------|---------|
| `RecursoNoEncontradoException` | 404 | "Recurso no encontrado con id: {id}" |
| `IllegalArgumentException` | 400 | "La lámina número X ya existe en este álbum" |
| `BadCredentialsException` | 401 | - |
| Exception (genérica) | 500 | "Error interno del servidor" |

#### Ejemplo de Respuesta de Error

```json
{
  "timestamp": "2024-12-22T10:30:45.123456",
  "status": 404,
  "error": "Not Found",
  "message": "Álbum no encontrado con id: 999",
  "path": "/api/albums/999"
}
```

---

## Configuración

### application.properties

```properties
# Aplicación
spring.application.name=demo
server.port=8080
server.servlet.context-path=/api

# Base de Datos
spring.datasource.url=jdbc:mysql://localhost:3306/album_coleccionista?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true

# Logging
logging.level.root=INFO
logging.level.examen_final=DEBUG
```

### Notas de Configuración

- **`ddl-auto=update`**: Crea/actualiza tablas automáticamente
- **`useSSL=false`**: Desactiva SSL (desarrollo)
- **`serverTimezone=UTC`**: Zona horaria
- **`allowPublicKeyRetrieval=true`**: Permite autenticación

---

## Dependencias Principales

### Spring Framework
- **spring-boot-starter-data-jpa**: ORM, persistencia
- **spring-boot-starter-web**: API REST, Tomcat
- **spring-boot-starter-validation**: Validación de datos

### Base de Datos
- **mysql-connector-java**: Driver MySQL 8.x

### Utilidades
- **lombok**: Reducción de boilerplate (@Data, @Builder, etc.)
- **jackson-core**: Serialización JSON

### Testing (opcional)
- **spring-boot-starter-test**: JUnit 5, Mockito, etc.

---

## Características Avanzadas

### 1. Auditoría Automática (Temporal)
```java
@PrePersist
protected void onCreate() {
    fechaCreacion = LocalDateTime.now();
}

@PreUpdate
protected void onUpdate() {
    fechaActualizacion = LocalDateTime.now();
}
```

### 2. Cascada y Limpieza de Orfandad
```java
@OneToMany(
    mappedBy = "album",
    cascade = CascadeType.ALL,
    orphanRemoval = true
)
```
Eliminar un álbum también elimina todas sus láminas.

### 3. CORS Habilitado
```java
@CrossOrigin(origins = "*")
```
Permite peticiones desde cualquier origen.

### 4. Transaccionalidad
```java
@Transactional
@Transactional(readOnly = true)
```
Asegura consistencia de datos.

---

## Casos de Uso Principales

### Caso 1: Nuevo Coleccionista
```
1. Crear álbum nuevo
2. Crear primeras láminas
3. Consultar progreso (faltantes)
```

### Caso 2: Compra de Sobre de Láminas
```
1. Cargar números de láminas obtenidas
2. Sistema calcula automáticamente repetidas
3. Consulta qué falta para completar
```

### Caso 3: Gestión de Múltiples Álbumes
```
1. Crear varios álbumes
2. Filtrar por tipo de láminas
3. Comparar progreso entre colecciones
```

---

## Métricas y KPIs

Para un álbum, se pueden calcular:
- **Completitud**: (Láminas obtenidas únicas / Total) × 100
- **Repetidas Totales**: Suma de repeticiones
- **Faltantes**: Cantidad de láminas no obtenidas
- **Promedio de Dupes**: Repetidas totales / Láminas diferentes

---

## Próximas Mejoras (Futuro)

- [ ] Autenticación y autorización (JWT)
- [ ] Intercambio de láminas entre usuarios
- [ ] Notificaciones de láminas encontradas
- [ ] Estadísticas avanzadas y gráficos
- [ ] Integración con APIs de precios
- [ ] App móvil nativa
- [ ] Marketplace de láminas
- [ ] QR/Código de barras en láminas


# 📚 Sistema de Gestión de Coleccionistas de Láminas
## Proyecto Final - Desarrollo de Software 2

[![Java](https://img.shields.io/badge/Java-21-orange)](https://www.java.com)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.9-green)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0%2B-blue)](https://www.mysql.com)
[![REST API](https://img.shields.io/badge/REST%20API-Full%20CRUD-yellow)](https://restfulapi.net)

---

## 📖 Descripción General

Sistema web de gestión para coleccionistas de láminas de álbumes que permite:

✅ **Crear y gestionar álbumes** de cualquier tipo (Panini, Trading Cards, etc.)  
✅ **Administrar láminas** con información detallada  
✅ **Identificar automáticamente** láminas faltantes y repetidas  
✅ **Cargar láminas masivamente** desde listados  
✅ **Consultar estadísticas** de colecciones  

---

## 🚀 Inicio Rápido

### Requisitos
- **Java 21+**
- **MySQL 8.0+**
- **Maven** (incluido como wrapper)
- **Postman** (opcional, para pruebas)

### Instalación y Ejecución

```bash
# 1. Clonar o descargar el proyecto
cd ExamenFinal

# 2. Compilar
.\mvnw clean compile

# 3. Ejecutar
.\mvnw spring-boot:run

# 4. La API estará disponible en http://localhost:8080/api
```

---

## 📋 Contenido del Repositorio

```
├── VALIDACION_PROYECTO.md          ← Reporte de validación de requerimientos
├── GUIA_EJECUCION_PRUEBAS.md       ← Instrucciones paso a paso para ejecutar
├── ESPECIFICACION_TECNICA.md       ← Documentación técnica detallada
├── README.md                        ← Este archivo
├── Coleccion_API_Postman.json      ← Colección lista para importar en Postman
├── pom.xml                         ← Configuración Maven
└── src/
    ├── main/
    │   ├── java/examen_final/demo/
    │   │   ├── controller/         ← Endpoints REST
    │   │   ├── service/            ← Lógica de negocio
    │   │   ├── model/              ← Entidades JPA
    │   │   ├── repository/         ← Acceso a datos
    │   │   ├── dto/                ← Objetos de transferencia
    │   │   └── exception/          ← Manejo de excepciones
    │   └── resources/
    │       ├── application.properties
    │       ├── static/
    │       └── templates/
    └── test/
```

---

## 🏗️ Arquitectura

### Capas de la Aplicación

```
┌─────────────────────────────────────────┐
│     REST Controllers (@RestController)   │
│  AlbumController | LaminaController      │
├─────────────────────────────────────────┤
│     Service Layer (@Service)             │
│  AlbumService | LaminaService            │
├─────────────────────────────────────────┤
│     Repository Layer (JPA)               │
│  AlbumRepository | LaminaRepository      │
├─────────────────────────────────────────┤
│     MySQL Database                       │
│  Tables: albumes | laminas               │
└─────────────────────────────────────────┘
```

---

## 📊 Modelo de Datos

### Tabla: ALBUMES
| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | BIGINT | Clave primaria |
| nombre | VARCHAR(100) | Nombre del álbum |
| descripcion | VARCHAR(500) | Descripción |
| imagen | VARCHAR(255) | URL de imagen |
| fechaLanzamiento | DATETIME | Fecha de lanzamiento |
| tipoLaminas | VARCHAR(50) | Tipo (Figuritas, Trading Cards, etc.) |
| totalLaminas | INT | Total de láminas esperadas |
| fechaCreacion | DATETIME | Auditoría |
| fechaActualizacion | DATETIME | Auditoría |

### Tabla: LAMINAS
| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | BIGINT | Clave primaria |
| numero | INT | Número de lámina |
| nombre | VARCHAR(255) | Nombre/Jugador |
| descripcion | VARCHAR(500) | Descripción |
| imagen | VARCHAR(255) | URL de foto |
| cantidadObtenida | INT | Veces obtenida |
| fechaCreacion | DATETIME | Auditoría |
| fechaActualizacion | DATETIME | Auditoría |
| album_id | BIGINT | FK a Album |

---

## 🔌 API Endpoints

### Albums
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/albums` | Crear álbum |
| GET | `/api/albums` | Obtener todos |
| GET | `/api/albums/{id}` | Obtener uno |
| GET | `/api/albums/tipo/{tipo}` | Filtrar por tipo |
| PUT | `/api/albums/{id}` | Actualizar |
| DELETE | `/api/albums/{id}` | Eliminar |

### Láminas
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/albums/{albumId}/laminas` | Crear lámina |
| GET | `/api/albums/{albumId}/laminas` | Obtener todas |
| GET | `/api/albums/{albumId}/laminas/{id}` | Obtener una |
| GET | `/api/albums/{albumId}/laminas/faltantes` | **Láminas no obtenidas** |
| GET | `/api/albums/{albumId}/laminas/repetidas` | **Láminas repetidas** |
| POST | `/api/albums/{albumId}/laminas/cargar` | **Cargar masivo** |
| PUT | `/api/albums/{albumId}/laminas/{id}` | Actualizar |
| POST | `/api/albums/{albumId}/laminas/{id}/incrementar` | Sumar cantidad |
| DELETE | `/api/albums/{albumId}/laminas/{id}` | Eliminar |

---

## 📝 Ejemplos de Uso

### 1. Crear Álbum
```bash
curl -X POST http://localhost:8080/api/albums \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Panini World Cup 2022",
    "descripcion": "Álbum oficial de figuritas",
    "tipoLaminas": "Figuritas",
    "totalLaminas": 670
  }'
```

### 2. Crear Lámina
```bash
curl -X POST http://localhost:8080/api/albums/1/laminas \
  -H "Content-Type: application/json" \
  -d '{
    "numero": 1,
    "nombre": "Messi",
    "cantidadObtenida": 2
  }'
```

### 3. Cargar Múltiples Láminas
```bash
curl -X POST http://localhost:8080/api/albums/1/laminas/cargar \
  -H "Content-Type: application/json" \
  -d '{
    "numeros": [1, 2, 3, 1, 2, 5, 6]
  }'
```

### 4. Ver Láminas Faltantes
```bash
curl http://localhost:8080/api/albums/1/laminas/faltantes
```

### 5. Ver Láminas Repetidas
```bash
curl http://localhost:8080/api/albums/1/laminas/repetidas
```

---

## 📚 Documentación Adicional

| Documento | Contenido |
|-----------|----------|
| **VALIDACION_PROYECTO.md** | Reporte de cumplimiento de requerimientos |
| **GUIA_EJECUCION_PRUEBAS.md** | Instrucciones detalladas para ejecutar y probar |
| **ESPECIFICACION_TECNICA.md** | Documentación técnica completa y detallada |
| **Coleccion_API_Postman.json** | Colección de Postman lista para importar |

---

## ✅ Requerimientos Cumplidos

### 1. Configuración del Proyecto ✅
- [x] Proyecto Maven con Spring Initializr
- [x] Spring Boot 3.5.9
- [x] Java 21
- [x] Conexión MySQL configurada
- [x] Dependencias correctas en pom.xml

### 2. Modelo de Datos y API REST ✅
- [x] Entidad Album con todos los campos
- [x] Entidad Lamina con foto opcional
- [x] CRUD completo para Albums (6 endpoints)
- [x] CRUD completo para Láminas (9 endpoints)

### 3. Funcionalidades Especiales ✅
- [x] Carga masiva de láminas
- [x] Identificación automática de láminas faltantes
- [x] Identificación automática de láminas repetidas
- [x] Cálculo de cantidad de repetidas por lámina

### 4. Documentación y Pruebas ✅
- [x] Documentación completa con ejemplos
- [x] Colección Postman funcional
- [x] Especificación técnica detallada
- [x] Guía de ejecución y pruebas

---

## 🛠️ Stack Tecnológico

| Componente | Versión | Propósito |
|-----------|---------|----------|
| Java | 21 LTS | Lenguaje de programación |
| Spring Boot | 3.5.9 | Framework web |
| Spring Data JPA | 3.5.9 | ORM y persistencia |
| MySQL | 8.0+ | Base de datos |
| Lombok | 1.18+ | Reducción de boilerplate |
| Maven | 3.9+ | Gestor de dependencias |

---

## 🔧 Configuración de Base de Datos

### Archivo: application.properties
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/album_coleccionista
spring.datasource.username=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
```

### Crear base de datos manualmente (opcional)
```sql
CREATE DATABASE album_coleccionista;
```

La aplicación creará las tablas automáticamente con `ddl-auto=update`.

---

## 🧪 Pruebas

### Importar Colección en Postman
1. Abrir Postman
2. Click en **Import**
3. Seleccionar archivo **Coleccion_API_Postman.json**
4. ¡Listo! Todos los endpoints están configurados

### Prueba Rápida
```bash
# Verificar que la API responde
curl http://localhost:8080/api/albums

# Debería retornar un array JSON (inicialmente vacío)
[]
```

---

## 📈 Flujo de Uso Típico

```
1. Crear un álbum nuevo
   ↓
2. Crear láminas una a una O cargar masivamente
   ↓
3. Consultar láminas faltantes
   ↓
4. Consultar láminas repetidas
   ↓
5. Gestionar colección en base al informe
```

---

## ⚠️ Manejo de Errores

### Errores Comunes

| Error | Causa | Solución |
|-------|-------|----------|
| Connection refused | MySQL no está corriendo | Iniciar MySQL |
| No such host | URL incorrecta en BD | Verificar application.properties |
| Lámina duplicada | Número repetido en mismo álbum | Usar cargar masivo para evitar |
| Recurso no encontrado | ID inexistente | Verificar IDs correctos |

---

## 📞 Soporte

Para consultas sobre el proyecto:
1. Revisar documentación en **ESPECIFICACION_TECNICA.md**
2. Revisar guía de ejecución en **GUIA_EJECUCION_PRUEBAS.md**
3. Consultar ejemplos de Postman en **Coleccion_API_Postman.json**

---

## 📄 Licencia

Este proyecto es parte del curso **Desarrollo de Software 2** de la institución CIISA.

---

## 👨‍💻 Autor

Desarrollado como proyecto final del curso de Desarrollo de Software 2.

**Fecha:** Diciembre 2024

---

## 🎯 Próximos Pasos

Después de revisar este proyecto:

1. ✅ Leer **VALIDACION_PROYECTO.md** para confirmar cumplimiento
2. ✅ Seguir pasos en **GUIA_EJECUCION_PRUEBAS.md** para ejecutar
3. ✅ Consultar **ESPECIFICACION_TECNICA.md** para entender la implementación
4. ✅ Importar colección de Postman y ejecutar pruebas

---

**Status Actual:** ✅ Proyecto completado y documentado


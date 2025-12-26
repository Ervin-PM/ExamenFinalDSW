# GUÍA DE EJECUCIÓN Y PRUEBAS
## Sistema de Gestión de Coleccionistas de Láminas


##  EJECUCIÓN DE LA APLICACIÓN


**Verificar conectividad:**
```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/albums" -Method Get
```

**URL Base:** `http://localhost:8081/api`

---

##  PRUEBAS DE ENDPOINTS CON POSTMAN

### 4.1 Importar la Colección

1. Abrir Postman
2. Clic en **Import**
3. Seleccionar archivo `Coleccion_API_Postman.json`
4. Clic en **Import**

###  Estructura de la Colección

```
Sistema de Gestión de Coleccionistas de Láminas
├── Albums
│   ├── Crear Album (POST)
│   ├── Obtener Todos los Albums (GET)
│   ├── Obtener Album por ID (GET)
│   ├── Obtener Albums por Tipo (GET)
│   ├── Actualizar Album (PUT)
│   └── Eliminar Album (DELETE)
└── Láminas
    ├── Crear Lámina (POST)
    ├── Obtener Láminas del Album (GET)
    ├── Obtener Lámina por ID (GET)
    ├── Actualizar Lámina (PUT)
    ├── Eliminar Lámina (DELETE)
    ├── Incrementar Cantidad (POST)
    ├── Obtener Láminas Faltantes (GET)
    ├── Obtener Láminas Repetidas (GET)
    └── Cargar Láminas desde Listado (POST)
```

---

##  PRUEBAS DETALLADAS DE CADA ENDPOINT

### 5.1 ALBUMS - CREAR NUEVO ALBUM

**Endpoint:** `POST http://localhost:8081/api/albums`

**PowerShell:**
```powershell
$json = @'
{
  "nombre": "Panini World Cup 2022",
  "descripcion": "Álbum oficial de figuritas del mundial",
  "tipoLaminas": "Figuritas",
  "totalLaminas": 670
}
'@

$response = Invoke-RestMethod -Uri "http://localhost:8081/api/albums" `
  -Method POST `
  -ContentType "application/json" `
  -Body $json

$response | ConvertTo-Json
```

**Request Body:**
```json
{
  "nombre": "Panini World Cup 2022",
  "descripcion": "Álbum oficial de figuritas del mundial",
  "imagen": "https://example.com/album.jpg",
  "fechaLanzamiento": "2022-10-01T00:00:00",
  "tipoLaminas": "Figuritas",
  "totalLaminas": 670
}
```

**Response Esperado (201 Created):**
```json
{
  "id": 1,
  "nombre": "Panini World Cup 2022",
  "descripcion": "Álbum oficial de figuritas del mundial",
  "imagen": "https://example.com/album.jpg",
  "fechaLanzamiento": "2022-10-01T00:00:00",
  "tipoLaminas": "Figuritas",
  "totalLaminas": 670,
  "fechaCreacion": "2024-12-22T10:30:45",
  "fechaActualizacion": null
}
```

###  ALBUMS - OBTENER TODOS

**Endpoint:** `GET http://localhost:8081/api/albums`

**PowerShell:**
```powershell
$albums = Invoke-RestMethod -Uri "http://localhost:8081/api/albums" -Method Get
$albums.value | Format-Table id, nombre, tipoLaminas, totalLaminas
```

**Response Esperado (200 OK):**
```json
[
  {
    "id": 1,
    "nombre": "Panini World Cup 2022",
    ...
  }
]
```

###  ALBUMS - OBTENER POR ID

**Endpoint:** `GET http://localhost:8081/api/albums/1`

**Response Esperado (200 OK):**
```json
{
  "id": 1,
  "nombre": "Panini World Cup 2022",
  "descripcion": "Álbum oficial de figuritas del mundial",
  "imagen": "https://example.com/album.jpg",
  "fechaLanzamiento": "2022-10-01T00:00:00",
  "tipoLaminas": "Figuritas",
  "totalLaminas": 670,
  "fechaCreacion": "2024-12-22T10:30:45",
  "fechaActualizacion": null
}
```

###  ALBUMS - OBTENER POR TIPO

**Endpoint:** `GET http://localhost:8081/api/albums/tipo/Figuritas`

**Response Esperado (200 OK):**
```json
[
  {
    "id": 1,
    "nombre": "Panini World Cup 2022",
    "tipoLaminas": "Figuritas",
    ...
  }
]
```

###  ALBUMS - ACTUALIZAR

**Endpoint:** `PUT http://localhost:8081/api/albums/1`

**Request Body:**
```json
{
  "nombre": "Panini World Cup 2022 - Edición Deluxe",
  "descripcion": "Álbum oficial actualizado"
}
```

**Response Esperado (200 OK):**
```json
{
  "id": 1,
  "nombre": "Panini World Cup 2022 - Edición Deluxe",
  "descripcion": "Álbum oficial actualizado",
  ...
}
```

###  LAMINAS - CREAR NUEVA LAMINA

**Endpoint:** `POST http://localhost:8081/api/albums/1/laminas`

**Request Body:**
```json
{
  "numero": 1,
  "nombre": "Messi",
  "descripcion": "Lionel Messi - Argentina",
  "imagen": "https://example.com/messi.jpg",
  "cantidadObtenida": 2
}
```

**Response Esperado (201 Created):**
```json
{
  "id": 1,
  "numero": 1,
  "nombre": "Messi",
  "descripcion": "Lionel Messi - Argentina",
  "imagen": "https://example.com/messi.jpg",
  "cantidadObtenida": 2,
  "fechaCreacion": "2024-12-22T10:35:20",
  "fechaActualizacion": null
}
```

###  LAMINAS - OBTENER POR ALBUM

**Endpoint:** `GET http://localhost:8081/api/albums/1/laminas`

**Response Esperado (200 OK):**
```json
[
  {
    "id": 1,
    "numero": 1,
    "nombre": "Messi",
    "cantidadObtenida": 2,
    ...
  }
]
```

###  LAMINAS - OBTENER FALTANTES

**Endpoint:** `GET http://localhost:8081/api/albums/1/laminas/faltantes`

**Response Esperado (200 OK):**
```json
[
  {
    "numero": 2,
    "nombre": "Cristiano Ronaldo",
    "descripcion": "Cristiano Ronaldo - Portugal"
  },
  {
    "numero": 3,
    "nombre": "Mbappé",
    "descripcion": "Kylian Mbappé - Francia"
  }
]
```

###  LAMINAS - OBTENER REPETIDAS

**Endpoint:** `GET http://localhost:8081/api/albums/1/laminas/repetidas`

**Response Esperado (200 OK):**
```json
[
  {
    "numero": 1,
    "nombre": "Messi",
    "cantidadRepetida": 1
  }
]
```

###  LAMINAS - CARGAR DESDE LISTADO

**Endpoint:** `POST http://localhost:8081/api/albums/1/laminas/cargar`

**Request Body:**
```json
{
  "numeros": [1, 2, 3, 1, 2, 5, 6, 7, 1]
}
```

**Response Esperado (200 OK):**
```json
"Láminas cargadas exitosamente"
```

###  LAMINAS - INCREMENTAR CANTIDAD

**Endpoint:** `POST http://localhost:8081/api/albums/1/laminas/1/incrementar`

**Response Esperado (200 OK):**
```json
{
  "id": 1,
  "numero": 1,
  "nombre": "Messi",
  "cantidadObtenida": 3,
  "fechaActualizacion": "2024-12-22T10:40:15"
}
```

###  LAMINAS - ELIMINAR

**Endpoint:** `DELETE http://localhost:8081/api/albums/1/laminas/1`

**Response Esperado:** `204 No Content` (sin cuerpo)

###  ALBUMS - ELIMINAR

**Endpoint:** `DELETE http://localhost:8081/api/albums/1`

**Response Esperado:** `204 No Content` (sin cuerpo)

---

##  PRUEBA DE FLUJO COMPLETO

### Escenario: Gestionar colección de Panini World Cup

#### Paso 1: Crear un álbum
```
POST /api/albums
Body: { "nombre": "Panini World Cup 2022", ... }
```
Nota el ID devuelto (ejemplo: 1)

#### Paso 2: Crear láminas individuales
```
POST /api/albums/1/laminas
Body: { "numero": 1, "nombre": "Messi", "cantidadObtenida": 1 }

POST /api/albums/1/laminas
Body: { "numero": 2, "nombre": "Cristiano", "cantidadObtenida": 0 }

POST /api/albums/1/laminas
Body: { "numero": 3, "nombre": "Mbappé", "cantidadObtenida": 2 }
```

#### Paso 3: Cargar múltiples láminas
```
POST /api/albums/1/laminas/cargar
Body: { "numeros": [1, 2, 1, 3, 4, 5] }
```

#### Paso 4: Obtener láminas faltantes
```
GET /api/albums/1/laminas/faltantes
```
Resultado: Láminas donde cantidadObtenida = 0

#### Paso 5: Obtener láminas repetidas
```
GET /api/albums/1/laminas/repetidas
```
Resultado: Láminas donde cantidadObtenida > 1

---

##  CÓDIGOS DE RESPUESTA HTTP

| Código | Significado | Ejemplo |
|--------|-------------|---------|
| 200 | OK - Solicitud exitosa | GET, PUT |
| 201 | Created - Recurso creado | POST de album |
| 204 | No Content - Eliminación exitosa | DELETE |
| 400 | Bad Request - Datos inválidos | Lámina duplicada |
| 404 | Not Found - Recurso no existe | GET de album inexistente |
| 500 | Server Error - Error interno | Error en la BD |

---

##  MANEJO DE EXCEPCIONES

### Excepción: Álbum no encontrado
**HTTP:** 404 Not Found
```json
{
  "timestamp": "2024-12-22T10:30:45",
  "status": 404,
  "error": "Not Found",
  "message": "Álbum no encontrado con id: 999"
}
```

### Excepción: Lámina duplicada
**HTTP:** 400 Bad Request
```json
{
  "message": "La lámina número 1 ya existe en este álbum"
}
```

---

##  VERIFICACIÓN DE LA BASE DE DATOS

### Ver tabla de álbumes
```sql
SELECT * FROM album_coleccionista.albumes;
```

### Ver tabla de láminas
```sql
SELECT * FROM album_coleccionista.laminas;
```

### Ver láminas de un álbum específico
```sql
SELECT l.* FROM album_coleccionista.laminas l
WHERE l.album_id = 1
ORDER BY l.numero;
```

### Ver estadísticas de un álbum
```sql
SELECT 
    a.id,
    a.nombre,
    COUNT(l.id) as total_laminas,
    SUM(CASE WHEN l.cantidad_obtenida = 0 THEN 1 ELSE 0 END) as faltantes,
    SUM(CASE WHEN l.cantidad_obtenida > 1 THEN 1 ELSE 0 END) as repetidas
FROM album_coleccionista.albumes a
LEFT JOIN album_coleccionista.laminas l ON a.id = l.album_id
GROUP BY a.id, a.nombre;
```

---

## TROUBLESHOOTING

### Problema: "Connection refused"
**Solución:** Verificar que MySQL está ejecutándose

### Problema: "No such host name"
**Solución:** Verificar la URL en `application.properties`

### Problema: "JAVA_HOME not set"
**Solución:**
```powershell
$env:JAVA_HOME = "C:\java-21-openjdk..."
```

### Problema: "Port 8080 already in use"
**Solución:** Cambiar puerto en `application.properties`:
```properties
server.port=8081
```
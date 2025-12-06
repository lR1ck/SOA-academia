# Ejemplos de Peticiones cURL - API REST Cursos

Base URL: `http://localhost:10000/api/cursos`

## 1. POST /api/cursos - Crear Curso

### Ejemplo 1: Crear curso completo
```bash
curl -X POST http://localhost:10000/api/cursos \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Desarrollo Web Avanzado",
    "descripcion": "Curso avanzado de desarrollo web con frameworks modernos",
    "fechaInicio": "2025-03-15",
    "creditos": 8
  }'
```

**Respuesta esperada (201 Created):**
```json
{
  "id": 1,
  "nombre": "Desarrollo Web Avanzado",
  "descripcion": "Curso avanzado de desarrollo web con frameworks modernos",
  "fechaInicio": "2025-03-15",
  "creditos": 8,
  "activo": true
}
```

### Ejemplo 2: Crear curso sin descripción (opcional)
```bash
curl -X POST http://localhost:10000/api/cursos \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Matemáticas Discretas",
    "fechaInicio": "2025-04-01",
    "creditos": 6
  }'
```

### Ejemplo 3: Error - Fecha pasada (400 Bad Request)
```bash
curl -X POST http://localhost:10000/api/cursos \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Curso Antiguo",
    "fechaInicio": "2020-01-01",
    "creditos": 5
  }'
```

### Ejemplo 4: Error - Validación de campos (400 Bad Request)
```bash
curl -X POST http://localhost:10000/api/cursos \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "",
    "fechaInicio": "2025-03-15",
    "creditos": 15
  }'
```

---

## 2. GET /api/cursos/buscar?nombre={nombre} - Buscar por Nombre

### Ejemplo 1: Búsqueda exitosa
```bash
curl -X GET "http://localhost:10000/api/cursos/buscar?nombre=Web"
```

**Respuesta esperada (200 OK):**
```json
[
  {
    "id": 1,
    "nombre": "Desarrollo Web Avanzado",
    "descripcion": "Curso avanzado de desarrollo web con frameworks modernos",
    "fechaInicio": "2025-03-15",
    "creditos": 8,
    "activo": true
  },
  {
    "id": 2,
    "nombre": "Programación Web",
    "descripcion": "Desarrollo de aplicaciones web modernas",
    "fechaInicio": "2025-01-15",
    "creditos": 8,
    "activo": true
  }
]
```

### Ejemplo 2: Búsqueda con espacios
```bash
curl -X GET "http://localhost:10000/api/cursos/buscar?nombre=Desarrollo%20Web"
```

### Ejemplo 3: Búsqueda case-insensitive
```bash
curl -X GET "http://localhost:10000/api/cursos/buscar?nombre=web"
```

### Ejemplo 4: No encontrado (404 Not Found)
```bash
curl -X GET "http://localhost:10000/api/cursos/buscar?nombre=NoExiste"
```

**Respuesta esperada:**
```json
{
  "timestamp": "2025-12-05T10:30:00",
  "status": 404,
  "error": "Recurso no encontrado",
  "mensaje": "No se encontraron cursos con el nombre: NoExiste"
}
```

---

## 3. GET /api/cursos/buscar?fecha={fecha} - Buscar por Fecha

### Ejemplo 1: Búsqueda exitosa
```bash
curl -X GET "http://localhost:10000/api/cursos/buscar?fecha=2025-03-15"
```

**Respuesta esperada (200 OK):**
```json
[
  {
    "id": 1,
    "nombre": "Desarrollo Web Avanzado",
    "descripcion": "Curso avanzado de desarrollo web con frameworks modernos",
    "fechaInicio": "2025-03-15",
    "creditos": 8,
    "activo": true
  }
]
```

### Ejemplo 2: No encontrado (404 Not Found)
```bash
curl -X GET "http://localhost:10000/api/cursos/buscar?fecha=2025-12-31"
```

### Ejemplo 3: Error - Formato de fecha inválido (400 Bad Request)
```bash
curl -X GET "http://localhost:10000/api/cursos/buscar?fecha=15-03-2025"
```

---

## 4. PUT /api/cursos/{id} - Actualizar Curso

### Ejemplo 1: Actualizar todos los campos
```bash
curl -X PUT http://localhost:10000/api/cursos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Desarrollo Web Full Stack",
    "descripcion": "Curso completo de desarrollo web frontend y backend",
    "fechaInicio": "2025-04-01",
    "creditos": 9,
    "activo": true
  }'
```

**Respuesta esperada (200 OK):**
```json
{
  "id": 1,
  "nombre": "Desarrollo Web Full Stack",
  "descripcion": "Curso completo de desarrollo web frontend y backend",
  "fechaInicio": "2025-04-01",
  "creditos": 9,
  "activo": true
}
```

### Ejemplo 2: Actualizar solo el nombre
```bash
curl -X PUT http://localhost:10000/api/cursos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Desarrollo Web Profesional"
  }'
```

### Ejemplo 3: Actualizar solo la descripción
```bash
curl -X PUT http://localhost:10000/api/cursos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "descripcion": "Nueva descripción actualizada del curso"
  }'
```

### Ejemplo 4: Desactivar un curso
```bash
curl -X PUT http://localhost:10000/api/cursos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "activo": false
  }'
```

### Ejemplo 5: Error - Curso no encontrado (404 Not Found)
```bash
curl -X PUT http://localhost:10000/api/cursos/999 \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Curso Actualizado"
  }'
```

**Respuesta esperada:**
```json
{
  "timestamp": "2025-12-05T10:35:00",
  "status": 404,
  "error": "Recurso no encontrado",
  "mensaje": "Curso no encontrado con ID: 999"
}
```

### Ejemplo 6: Error - Fecha pasada (400 Bad Request)
```bash
curl -X PUT http://localhost:10000/api/cursos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "fechaInicio": "2020-01-01"
  }'
```

---

## Pruebas con Verbose (para debugging)

Para ver los headers y detalles de la petición/respuesta, añade `-v`:

```bash
curl -v -X GET "http://localhost:10000/api/cursos/buscar?nombre=Web"
```

---

## Pruebas con Pretty Print

Para formatear el JSON de respuesta, usa `jq` (si está instalado):

```bash
curl -X GET "http://localhost:10000/api/cursos/buscar?nombre=Web" | jq
```

---

## Notas Importantes

1. **Formato de fecha**: Siempre usar `yyyy-MM-dd` (ejemplo: `2025-03-15`)
2. **Content-Type**: Para POST y PUT, siempre incluir `Content-Type: application/json`
3. **Puerto**: El servicio corre en el puerto `10000` (configurado en application.properties)
4. **CORS**: Está habilitado para `http://localhost:3000` (frontend)
5. **Validaciones**:
   - Nombre: obligatorio, máximo 100 caracteres
   - Descripción: opcional, máximo 500 caracteres
   - Fecha de inicio: obligatoria, no puede ser pasada
   - Créditos: obligatorio, entre 1 y 10
   - Activo: por defecto `true`

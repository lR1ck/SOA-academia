# Sistema REST de Gestión de Cursos

Servicio REST para la gestión de cursos académicos - Universidad Autónoma Veracruzana

Parte del **Sistema de Integración Académica** (3 componentes: SOAP Service, REST Service, Frontend Web)

---

## 📋 Descripción

API REST desarrollada con Spring Boot 3.4.0 y Java 17 que proporciona endpoints para:
- ✅ Crear cursos académicos
- 🔍 Buscar cursos por nombre (búsqueda parcial)
- 📅 Buscar cursos por fecha de inicio
- ✏️ Actualizar información de cursos

---

## 🛠️ Tecnologías Utilizadas

- **Java**: 17
- **Spring Boot**: 3.4.0
- **Spring Data JPA**: Acceso a datos
- **MySQL**: Base de datos (Railway)
- **Jakarta Validation**: Validaciones de datos
- **Maven**: Gestión de dependencias
- **SLF4J**: Logging

---

## 📦 Estructura del Proyecto

```
sistema-cursos-rest/
├── src/main/java/com/uv/academico/sistema_cursos_rest/
│   ├── entity/
│   │   └── Curso.java                    # Entidad JPA
│   ├── repository/
│   │   └── CursoRepository.java          # Repositorio de datos
│   ├── service/
│   │   └── CursoService.java             # Lógica de negocio
│   ├── controller/
│   │   └── CursoController.java          # Controlador REST
│   ├── dto/
│   │   └── CursoDTO.java                 # DTO para transferencia
│   ├── exception/
│   │   ├── ResourceNotFoundException.java
│   │   └── GlobalExceptionHandler.java   # Manejo global de errores
│   ├── config/
│   │   └── CorsConfig.java               # Configuración CORS
│   └── SistemaCursosRestApplication.java # Clase principal
├── src/main/resources/
│   └── application.properties            # Configuración
├── sql/
│   └── crear_tabla_cursos.sql           # Script SQL
├── ejemplos-curl.md                      # Ejemplos de peticiones
└── README.md                             # Este archivo
```

---

## 🗄️ Modelo de Datos

### Entidad: Curso

| Campo         | Tipo      | Restricciones                    |
|---------------|-----------|----------------------------------|
| id            | Long      | PK, Auto-increment               |
| nombre        | String    | NOT NULL, max 100 caracteres     |
| descripcion   | String    | max 500 caracteres               |
| fechaInicio   | LocalDate | NOT NULL, >= fecha actual        |
| creditos      | Integer   | NOT NULL, entre 1 y 10           |
| activo        | Boolean   | NOT NULL, default TRUE           |

---

## 🚀 Instalación y Ejecución

### Prerrequisitos

- Java 17 o superior
- Maven 3.8+
- MySQL 8.x (Railway ya configurado)
- Git

### 1. Clonar el repositorio

```bash
git clone <url-repositorio>
cd sistema-cursos-rest/sistema-cursos-rest
```

### 2. Ejecutar el script SQL

Ejecuta el script `sql/crear_tabla_cursos.sql` en tu base de datos MySQL Railway.

```bash
mysql -h trolley.proxy.rlwy.net -P 34558 -u root -p railway < sql/crear_tabla_cursos.sql
```

### 3. Compilar el proyecto

```bash
./mvnw clean install
```

### 4. Ejecutar la aplicación

**Opción 1: Maven Wrapper**
```bash
./mvnw spring-boot:run
```

**Opción 2: JAR compilado**
```bash
java -jar target/sistema-cursos-rest-0.0.1-SNAPSHOT.jar
```

### 5. Verificar que el servicio está corriendo

```bash
curl http://localhost:10000/api/cursos/buscar?nombre=Web
```

La aplicación estará disponible en: **http://localhost:10000**

---

## 📡 Endpoints REST

### Base URL: `/api/cursos`

| Método | Endpoint                     | Descripción                          |
|--------|------------------------------|--------------------------------------|
| POST   | `/api/cursos`                | Crear un nuevo curso                 |
| GET    | `/api/cursos/buscar?nombre=` | Buscar cursos por nombre (parcial)   |
| GET    | `/api/cursos/buscar?fecha=`  | Buscar cursos por fecha de inicio    |
| PUT    | `/api/cursos/{id}`           | Actualizar un curso existente        |

### Detalles de Endpoints

#### 1. POST /api/cursos

**Request:**
```json
{
  "nombre": "Desarrollo Web Avanzado",
  "descripcion": "Curso avanzado de desarrollo web",
  "fechaInicio": "2025-03-15",
  "creditos": 8
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "nombre": "Desarrollo Web Avanzado",
  "descripcion": "Curso avanzado de desarrollo web",
  "fechaInicio": "2025-03-15",
  "creditos": 8,
  "activo": true
}
```

#### 2. GET /api/cursos/buscar?nombre={nombre}

**Request:**
```
GET /api/cursos/buscar?nombre=Web
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "nombre": "Desarrollo Web Avanzado",
    "descripcion": "Curso avanzado de desarrollo web",
    "fechaInicio": "2025-03-15",
    "creditos": 8,
    "activo": true
  }
]
```

#### 3. GET /api/cursos/buscar?fecha={fecha}

**Request:**
```
GET /api/cursos/buscar?fecha=2025-03-15
```

**Response (200 OK):** Array de cursos con esa fecha

#### 4. PUT /api/cursos/{id}

**Request:**
```json
{
  "nombre": "Desarrollo Web Full Stack",
  "creditos": 9
}
```

**Response (200 OK):** Curso actualizado completo

---

## 🧪 Pruebas con cURL

Ver archivo `ejemplos-curl.md` para ejemplos detallados de todas las operaciones.

**Ejemplo rápido:**
```bash
# Crear curso
curl -X POST http://localhost:10000/api/cursos \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Programación Web","descripcion":"Curso de desarrollo web","fechaInicio":"2025-03-15","creditos":8}'

# Buscar por nombre
curl "http://localhost:10000/api/cursos/buscar?nombre=Web"

# Buscar por fecha
curl "http://localhost:10000/api/cursos/buscar?fecha=2025-03-15"

# Actualizar curso
curl -X PUT http://localhost:10000/api/cursos/1 \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Desarrollo Web Full Stack"}'
```

---

## ✅ Validaciones Implementadas

### Campo: nombre
- ❌ No puede estar vacío
- ❌ Máximo 100 caracteres

### Campo: descripcion
- ✅ Opcional
- ❌ Máximo 500 caracteres

### Campo: fechaInicio
- ❌ No puede estar vacía
- ❌ No puede ser una fecha pasada
- ✅ Formato: `yyyy-MM-dd`

### Campo: creditos
- ❌ No puede estar vacío
- ❌ Debe ser mayor a 0
- ❌ Máximo 10

---

## 🚨 Manejo de Errores

Todos los errores devuelven un JSON estructurado:

### 404 Not Found
```json
{
  "timestamp": "2025-12-05T10:30:00",
  "status": 404,
  "error": "Recurso no encontrado",
  "mensaje": "No se encontraron cursos con el nombre: NoExiste"
}
```

### 400 Bad Request (Validación)
```json
{
  "timestamp": "2025-12-05T10:30:00",
  "status": 400,
  "error": "Error de validación",
  "errores": {
    "nombre": "El nombre del curso es obligatorio",
    "creditos": "Los créditos no pueden exceder 10"
  }
}
```

### 400 Bad Request (Fecha pasada)
```json
{
  "timestamp": "2025-12-05T10:30:00",
  "status": 400,
  "error": "Argumento inválido",
  "mensaje": "La fecha de inicio no puede ser una fecha pasada"
}
```

---

## 🔧 Configuración

### application.properties

```properties
# Puerto del servidor
server.port=10000

# Base de datos MySQL Railway
spring.datasource.url=jdbc:mysql://...
spring.datasource.username=root
spring.datasource.password=...

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# Logging
logging.level.com.uv.academico.sistema_cursos_rest=INFO

# CORS habilitado para frontend
# Ver: CorsConfig.java
```

---

## 🌐 CORS

CORS está habilitado para permitir peticiones desde:
- `http://localhost:3000` (Frontend web)

Métodos permitidos: GET, POST, PUT, DELETE, OPTIONS

---

## 📊 Logging

El servicio registra logs informativos de todas las operaciones:

```
2025-12-05 10:30:00 INFO  CursoService - Creando nuevo curso: Desarrollo Web
2025-12-05 10:30:01 INFO  CursoService - Curso creado exitosamente con ID: 1
2025-12-05 10:30:05 INFO  CursoService - Buscando cursos por nombre: Web
2025-12-05 10:30:05 INFO  CursoService - Se encontraron 2 curso(s)
```

---

## 🔗 Integración con Otros Componentes

Este servicio REST forma parte de un sistema más grande:

1. **SOAP Service (Python)** - Puerto 5001
   - Gestión de alumnos
   - Endpoints SOAP

2. **REST Service (Java)** - Puerto 10000 ← **Este proyecto**
   - Gestión de cursos
   - Endpoints REST

3. **Frontend Web (HTML/JS)** - Puerto 3000
   - Interfaz unificada
   - Consume ambos servicios

---

## 👥 Autor

**Universidad Autónoma Veracruzana**
Asignatura: Diseño y Práctica
Proyecto: Sistema de Integración Académica

---

## 📄 Licencia

Este proyecto es de uso académico para la Universidad Autónoma Veracruzana.

---

## 📞 Soporte

Para dudas o problemas:
1. Revisa los logs en consola
2. Verifica la conexión a MySQL Railway
3. Consulta el archivo `ejemplos-curl.md`
4. Revisa las validaciones en `GlobalExceptionHandler.java`

---

## 🎯 Próximos Pasos

- [ ] Implementar servicio SOAP (Python) para alumnos
- [ ] Desarrollar frontend web con HTML/JS
- [ ] Integrar ambos servicios en el frontend
- [ ] Añadir autenticación JWT
- [ ] Implementar paginación en búsquedas
- [ ] Añadir tests unitarios y de integración

# Sistema de Integración Académica - Universidad Autónoma Veracruzana

## Contexto del Proyecto

La Universidad Autónoma Veracruzana enfrenta una crisis de integración tecnológica entre sus sistemas informáticos. Estos sistemas se han desarrollado y evolucionado de forma independiente durante 5 años:

- **Sistema de Matrículas**: SOAP parcial (5 años de antigüedad)
- **Plataforma de Cursos Online**: API RESTful moderna pero aislada
- **Sistema de Calificaciones**: Base de datos independiente con API parcial
- **Aplicación Móvil**: Desarrollo reciente sin integración completa

## Objetivo del Proyecto

Desarrollar una **primera fase** de una plataforma web unificada que integre dos servicios académicos simples:
- 1 servicio implementado con **SOAP**
- 1 servicio implementado con **REST**
- 1 **frontend básico** que permita consumir ambos servicios

Esto permitirá a los estudiantes comprobar su información básica en la plataforma.

---

## Arquitectura del Sistema
```
┌─────────────────────────────────────────┐
│        Frontend Web (HTML/JS)           │
│         Puerto: 3000                    │
└──────────────┬──────────────────────────┘
               │
       ┌───────┴────────┐
       ▼                ▼
┌─────────────┐  ┌──────────────┐
│ SOAP Service│  │ REST Service │
│  (Python)   │  │   (Java)     │
│  Puerto:5001│  │  Puerto:8080 │
└──────┬──────┘  └──────┬───────┘
       │                │
       └────────┬───────┘
                ▼
         ┌─────────────┐
         │MySQL Railway│
         └─────────────┘
```

---

## Componente 1: Módulo Matrícula SOAP (Python + MySQL)

### Entidad: Alumno
```
- id (int, auto_increment, primary key)
- matricula (varchar(20), unique, not null)
- nombre (varchar(100), not null)
- apellido (varchar(100), not null)
- email (varchar(100), unique, not null)
- fecha_registro (datetime, default CURRENT_TIMESTAMP)
```

### Funciones Requeridas

1. **registrarAlumno**
   - Parámetros: matricula, nombre, apellido, email
   - Retorno: XML con confirmación y datos del alumno creado
   - Validación: matrícula única, email válido

2. **consultarAlumnoPorMatricula**
   - Parámetros: matricula
   - Retorno: XML con datos completos del alumno
   - Error: XML con mensaje si no existe

3. **eliminarAlumnos**
   - Parámetros: lista de matrículas (mínimo 2)
   - Proceso: 
     1. Consultar cada alumno por matrícula
     2. Validar que todos existan
     3. Eliminar todos o ninguno (transacción)
   - Retorno: XML con confirmación y lista de alumnos eliminados

### Especificaciones Técnicas
- Framework: Flask + Spyne (biblioteca SOAP para Python)
- Puerto: 5001
- Endpoint: `/soap`
- WSDL disponible en: `/soap?wsdl`
- Formato intercambio: XML estándar SOAP 1.1
- Base de datos: MySQL Railway (compartida con REST)

---

## Componente 2: Módulo Curso REST (Java + MySQL)

### Entidad: Curso
```
- id (Long, auto_increment, primary key)
- nombre (String, not null, max 100 chars)
- descripcion (String, max 500 chars)
- fechaInicio (LocalDate, not null, no puede ser pasada)
- creditos (Integer, not null, > 0, <= 10)
- activo (Boolean, default true)
```

### Endpoints REST Requeridos

1. **POST /api/cursos** - Registrar curso
   - Request Body: `{ nombre, descripcion, fechaInicio, creditos }`
   - Response: 201 Created + JSON del curso creado
   - Validaciones: campos obligatorios, fechaInicio >= hoy

2. **GET /api/cursos/buscar?nombre={nombre}** - Buscar por nombre
   - Query param: nombre (búsqueda parcial, case-insensitive)
   - Response: 200 OK + array de cursos coincidentes
   - Response: 404 si no encuentra ninguno

3. **GET /api/cursos/buscar?fecha={fecha}** - Buscar por fecha
   - Query param: fecha (formato: yyyy-MM-dd)
   - Response: 200 OK + array de cursos con esa fecha exacta
   - Response: 404 si no encuentra ninguno

4. **PUT /api/cursos/{id}** - Editar curso
   - Path param: id del curso
   - Request Body: `{ nombre?, descripcion?, fechaInicio?, creditos?, activo? }`
   - Response: 200 OK + JSON del curso actualizado
   - Response: 404 si el curso no existe

### Especificaciones Técnicas
- Framework: Spring Boot 3.4.0
- Java: 17
- Puerto: 8080
- Base URL: `/api/cursos`
- Formato intercambio: JSON
- Base de datos: MySQL Railway (compartida con SOAP)
- CORS: Habilitado para `http://localhost:3000`

### Estructura de Clases
```
com.uv.academico.cursos/
├── entity/
│   └── Curso.java
├── repository/
│   └── CursoRepository.java
├── service/
│   └── CursoService.java
├── controller/
│   └── CursoController.java
├── dto/
│   └── CursoDTO.java
├── exception/
│   ├── ResourceNotFoundException.java
│   └── GlobalExceptionHandler.java
└── config/
    └── CorsConfig.java
```

---

## Componente 3: Frontend Web Unificado (HTML/JS)

### Estructura
```
frontend/
├── index.html       # Página principal única
├── css/
│   └── styles.css   # Estilos modernos
└── js/
    └── app.js       # Lógica de consumo de servicios
```

### Funcionalidades Requeridas

#### Sección 1: Gestión de Alumnos (SOAP)
1. **Formulario Registro de Alumno**
   - Campos: Matrícula, Nombre, Apellido, Email
   - Botón: "Registrar Alumno"
   - Acción: POST a servicio SOAP → mostrar confirmación

2. **Formulario Eliminación de Alumnos**
   - Inputs dinámicos: Mínimo 2 matrículas
   - Botón: "Agregar Matrícula" (para añadir más inputs)
   - Botón: "Eliminar Alumnos"
   - Acción: Consultar cada matrícula → Confirmar → Eliminar

#### Sección 2: Gestión de Cursos (REST)
1. **Formulario Registro de Curso**
   - Campos: Nombre, Descripción, Fecha Inicio, Créditos
   - Botón: "Registrar Curso"
   - Acción: POST a `/api/cursos` → mostrar confirmación

2. **Formulario Búsqueda de Curso**
   - Radio buttons: "Por Nombre" / "Por Fecha"
   - Input: Texto de búsqueda
   - Botón: "Buscar Curso"
   - Acción: GET a `/api/cursos/buscar` → mostrar resultados

3. **Formulario Edición de Curso**
   - Se muestra después de buscar un curso
   - Campos pre-llenados: Nombre, Descripción, Fecha Inicio, Créditos
   - Botón: "Guardar Cambios"
   - Acción: PUT a `/api/cursos/{id}` → mostrar confirmación

### Especificaciones Técnicas
- **No usar frameworks** (vanilla JavaScript)
- Consumo de servicios con `fetch()` API
- SOAP: Enviar XML en request body, parsear XML en response
- REST: JSON nativo
- Manejo de errores: Mostrar mensajes claros al usuario
- Diseño: Responsive básico con Flexbox/Grid
- Puerto: 3000 (usar `python -m http.server 3000`)

---

## Configuración de Base de Datos

### MySQL Railway (Compartida)

**Tablas requeridas:**
```sql
-- Tabla para SOAP Service
CREATE TABLE alumnos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    matricula VARCHAR(20) UNIQUE NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    fecha_registro DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Tabla para REST Service
CREATE TABLE cursos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(500),
    fecha_inicio DATE NOT NULL,
    creditos INT NOT NULL CHECK (creditos > 0 AND creditos <= 10),
    activo BOOLEAN DEFAULT TRUE
);
```

**Conexión configurada en:**
- `rest-service/src/main/resources/application.properties` (Spring Boot)
- `soap-service/config.py` o similar (Python)

---

## Criterios de Evaluación

- ✅ Servicio SOAP funcional con 3 operaciones (registrar, consultar, eliminar)
- ✅ Servicio REST funcional con 4 endpoints (crear, buscar x2, editar)
- ✅ Frontend que consume ambos servicios correctamente
- ✅ Manejo apropiado de errores en todos los componentes
- ✅ Validaciones de datos en backend
- ✅ Comunicación correcta entre servicios y frontend
- ✅ Código limpio, comentado y estructurado

---

## Instrucciones de Ejecución

### 1. Servicio REST (Java)
```bash
cd rest-service
./mvnw spring-boot:run
# Disponible en: http://localhost:8080
```

### 2. Servicio SOAP (Python)
```bash
cd soap-service
pip install -r requirements.txt
python app.py
# Disponible en: http://localhost:5001
# WSDL en: http://localhost:5001/soap?wsdl
```

### 3. Frontend
```bash
cd frontend
python -m http.server 3000
# Disponible en: http://localhost:3000
```

---

## Notas Importantes para el Desarrollo

1. **SOAP Service debe implementarse primero las operaciones básicas**, luego añadir validaciones
2. **REST Service**: Seguir estructura Spring Boot estándar (Entity → Repository → Service → Controller)
3. **Frontend**: Implementar sección por sección, probar cada servicio independientemente
4. **CORS**: Debe estar habilitado en ambos backends para permitir peticiones desde `localhost:3000`
5. **Errores**: Devolver mensajes descriptivos en español
6. **Logs**: Incluir logs informativos en consola para debugging

---

## Tecnologías Utilizadas

- **Backend SOAP**: Python 3.x, Flask, Spyne, mysql-connector-python
- **Backend REST**: Java 17, Spring Boot 3.4.0, Spring Data JPA, MySQL Connector
- **Frontend**: HTML5, CSS3, JavaScript ES6+
- **Base de Datos**: MySQL 8.x (Railway)
- **Herramientas de Prueba**: Postman, SoapUI, cURL

---

## Entregables

1. Código fuente completo de los 3 componentes
2. Scripts SQL para creación de tablas
3. README.md con instrucciones de ejecución
4. Ejemplos de peticiones (cURL/Postman)
5. Documentación básica de endpoints

---

**Fecha límite**: [Tu fecha]  
**Asignatura**: Diseño y Práctica  
**Institución**: Universidad Autónoma Veracruzana
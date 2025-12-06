-- ============================================
-- Script SQL para crear tabla CURSOS
-- Sistema de Integración Académica - UAV
-- Base de datos: MySQL Railway
-- ============================================

-- Crear tabla cursos
CREATE TABLE IF NOT EXISTS cursos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(500),
    fecha_inicio DATE NOT NULL,
    creditos INT NOT NULL CHECK (creditos > 0 AND creditos <= 10),
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    INDEX idx_nombre (nombre),
    INDEX idx_fecha_inicio (fecha_inicio),
    INDEX idx_activo (activo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Datos de ejemplo para pruebas
-- ============================================

INSERT INTO cursos (nombre, descripcion, fecha_inicio, creditos, activo) VALUES
('Programación Web', 'Desarrollo de aplicaciones web modernas con HTML, CSS y JavaScript', '2025-01-15', 8, true),
('Base de Datos', 'Diseño e implementación de bases de datos relacionales y NoSQL', '2025-01-20', 8, true),
('Arquitectura de Software', 'Patrones de diseño y arquitectura de sistemas empresariales', '2025-02-01', 6, true),
('Desarrollo Móvil', 'Creación de aplicaciones móviles para Android e iOS', '2025-02-10', 7, true),
('Inteligencia Artificial', 'Fundamentos de IA y Machine Learning aplicado', '2025-02-15', 9, true);

-- ============================================
-- Verificar datos insertados
-- ============================================

SELECT * FROM cursos;

-- ============================================
-- Consultas útiles para pruebas
-- ============================================

-- Ver todos los cursos activos
SELECT * FROM cursos WHERE activo = true;

-- Buscar cursos por nombre (parcial)
SELECT * FROM cursos WHERE nombre LIKE '%Programación%';

-- Buscar cursos por fecha de inicio
SELECT * FROM cursos WHERE fecha_inicio = '2025-01-15';

-- Contar cursos por créditos
SELECT creditos, COUNT(*) as total FROM cursos GROUP BY creditos;

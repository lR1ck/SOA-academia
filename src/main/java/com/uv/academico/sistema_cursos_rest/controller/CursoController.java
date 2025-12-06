package com.uv.academico.sistema_cursos_rest.controller;

import com.uv.academico.sistema_cursos_rest.dto.CursoDTO;
import com.uv.academico.sistema_cursos_rest.service.CursoService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controlador REST para gestión de cursos
 * Expone endpoints para operaciones CRUD de cursos
 */
@RestController
@RequestMapping("/api/cursos")
@CrossOrigin(origins = "http://localhost:3000")
public class CursoController {

    private static final Logger logger = LoggerFactory.getLogger(CursoController.class);

    @Autowired
    private CursoService cursoService;

    /**
     * Endpoint: POST /api/cursos
     * Crea un nuevo curso
     * @param cursoDTO DTO con los datos del curso
     * @return ResponseEntity con el curso creado y status 201
     */
    @PostMapping
    public ResponseEntity<CursoDTO> crearCurso(@Valid @RequestBody CursoDTO cursoDTO) {
        logger.info("Petición POST /api/cursos - Crear curso: {}", cursoDTO.getNombre());

        CursoDTO cursoCreado = cursoService.crearCurso(cursoDTO);

        return new ResponseEntity<>(cursoCreado, HttpStatus.CREATED);
    }

    /**
     * Endpoint: GET /api/cursos/buscar?nombre={nombre}
     * Busca cursos por nombre (búsqueda parcial)
     * @param nombre Texto a buscar en el nombre del curso
     * @return ResponseEntity con lista de cursos encontrados y status 200
     */
    @GetMapping("/buscar")
    public ResponseEntity<List<CursoDTO>> buscarCursos(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fecha) {

        // Validar que se proporcione al menos un parámetro
        if (nombre == null && fecha == null) {
            throw new IllegalArgumentException("Debe proporcionar al menos un parámetro de búsqueda: 'nombre' o 'fecha'");
        }

        // Priorizar búsqueda por nombre si ambos están presentes
        if (nombre != null) {
            logger.info("Petición GET /api/cursos/buscar?nombre={}", nombre);
            List<CursoDTO> cursos = cursoService.buscarPorNombre(nombre);
            return new ResponseEntity<>(cursos, HttpStatus.OK);
        } else {
            logger.info("Petición GET /api/cursos/buscar?fecha={}", fecha);
            List<CursoDTO> cursos = cursoService.buscarPorFecha(fecha);
            return new ResponseEntity<>(cursos, HttpStatus.OK);
        }
    }

    /**
     * Endpoint: PUT /api/cursos/{id}
     * Actualiza un curso existente
     * @param id ID del curso a actualizar
     * @param cursoDTO DTO con los datos a actualizar
     * @return ResponseEntity con el curso actualizado y status 200
     */
    @PutMapping("/{id}")
    public ResponseEntity<CursoDTO> actualizarCurso(
            @PathVariable Long id,
            @RequestBody CursoDTO cursoDTO) {

        logger.info("Petición PUT /api/cursos/{} - Actualizar curso", id);

        CursoDTO cursoActualizado = cursoService.actualizarCurso(id, cursoDTO);

        return new ResponseEntity<>(cursoActualizado, HttpStatus.OK);
    }
}

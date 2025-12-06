package com.uv.academico.sistema_cursos_rest.service;

import com.uv.academico.sistema_cursos_rest.dto.CursoDTO;
import com.uv.academico.sistema_cursos_rest.entity.Curso;
import com.uv.academico.sistema_cursos_rest.exception.ResourceNotFoundException;
import com.uv.academico.sistema_cursos_rest.repository.CursoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de lógica de negocio para Curso
 * Gestiona operaciones CRUD y validaciones
 */
@Service
@Transactional
public class CursoService {

    private static final Logger logger = LoggerFactory.getLogger(CursoService.class);

    @Autowired
    private CursoRepository cursoRepository;

    /**
     * Crea un nuevo curso
     * @param cursoDTO DTO con los datos del curso
     * @return DTO del curso creado
     */
    public CursoDTO crearCurso(CursoDTO cursoDTO) {
        logger.info("Creando nuevo curso: {}", cursoDTO.getNombre());

        // Validar que la fecha de inicio no sea pasada
        if (cursoDTO.getFechaInicio().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser una fecha pasada");
        }

        Curso curso = convertirDTOaEntidad(cursoDTO);
        curso.setActivo(true); // Por defecto activo

        Curso cursoGuardado = cursoRepository.save(curso);
        logger.info("Curso creado exitosamente con ID: {}", cursoGuardado.getId());

        return convertirEntidadaDTO(cursoGuardado);
    }

    /**
     * Busca cursos por nombre (búsqueda parcial, case-insensitive)
     * @param nombre Texto a buscar en el nombre
     * @return Lista de cursos encontrados
     */
    @Transactional(readOnly = true)
    public List<CursoDTO> buscarPorNombre(String nombre) {
        logger.info("Buscando cursos por nombre: {}", nombre);

        List<Curso> cursos = cursoRepository.findByNombreContainingIgnoreCase(nombre);

        if (cursos.isEmpty()) {
            throw new ResourceNotFoundException("No se encontraron cursos con el nombre: " + nombre);
        }

        logger.info("Se encontraron {} curso(s)", cursos.size());
        return cursos.stream()
                .map(this::convertirEntidadaDTO)
                .collect(Collectors.toList());
    }

    /**
     * Busca cursos por fecha de inicio exacta
     * @param fecha Fecha de inicio a buscar
     * @return Lista de cursos con esa fecha
     */
    @Transactional(readOnly = true)
    public List<CursoDTO> buscarPorFecha(LocalDate fecha) {
        logger.info("Buscando cursos por fecha de inicio: {}", fecha);

        List<Curso> cursos = cursoRepository.findByFechaInicio(fecha);

        if (cursos.isEmpty()) {
            throw new ResourceNotFoundException("No se encontraron cursos con fecha de inicio: " + fecha);
        }

        logger.info("Se encontraron {} curso(s)", cursos.size());
        return cursos.stream()
                .map(this::convertirEntidadaDTO)
                .collect(Collectors.toList());
    }

    /**
     * Actualiza un curso existente
     * @param id ID del curso a actualizar
     * @param cursoDTO DTO con los datos a actualizar
     * @return DTO del curso actualizado
     */
    public CursoDTO actualizarCurso(Long id, CursoDTO cursoDTO) {
        logger.info("Actualizando curso con ID: {}", id);

        Curso cursoExistente = cursoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado con ID: " + id));

        // Actualizar solo los campos proporcionados (no nulos)
        if (cursoDTO.getNombre() != null && !cursoDTO.getNombre().isBlank()) {
            cursoExistente.setNombre(cursoDTO.getNombre());
        }

        if (cursoDTO.getDescripcion() != null) {
            cursoExistente.setDescripcion(cursoDTO.getDescripcion());
        }

        if (cursoDTO.getFechaInicio() != null) {
            // Validar que la nueva fecha no sea pasada
            if (cursoDTO.getFechaInicio().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("La fecha de inicio no puede ser una fecha pasada");
            }
            cursoExistente.setFechaInicio(cursoDTO.getFechaInicio());
        }

        if (cursoDTO.getCreditos() != null) {
            cursoExistente.setCreditos(cursoDTO.getCreditos());
        }

        if (cursoDTO.getActivo() != null) {
            cursoExistente.setActivo(cursoDTO.getActivo());
        }

        Curso cursoActualizado = cursoRepository.save(cursoExistente);
        logger.info("Curso actualizado exitosamente con ID: {}", cursoActualizado.getId());

        return convertirEntidadaDTO(cursoActualizado);
    }

    /**
     * Convierte una entidad Curso a DTO
     */
    private CursoDTO convertirEntidadaDTO(Curso curso) {
        return new CursoDTO(
                curso.getId(),
                curso.getNombre(),
                curso.getDescripcion(),
                curso.getFechaInicio(),
                curso.getCreditos(),
                curso.getActivo()
        );
    }

    /**
     * Convierte un DTO a entidad Curso
     */
    private Curso convertirDTOaEntidad(CursoDTO dto) {
        Curso curso = new Curso();
        curso.setNombre(dto.getNombre());
        curso.setDescripcion(dto.getDescripcion());
        curso.setFechaInicio(dto.getFechaInicio());
        curso.setCreditos(dto.getCreditos());

        if (dto.getActivo() != null) {
            curso.setActivo(dto.getActivo());
        }

        return curso;
    }
}

package com.uv.academico.sistema_cursos_rest.repository;

import com.uv.academico.sistema_cursos_rest.entity.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repositorio para la entidad Curso
 * Proporciona métodos de acceso a datos para cursos
 */
@Repository
public interface CursoRepository extends JpaRepository<Curso, Long> {

    /**
     * Busca cursos cuyo nombre contenga el texto proporcionado (case-insensitive)
     * @param nombre Texto a buscar en el nombre del curso
     * @return Lista de cursos que coinciden con la búsqueda
     */
    @Query("SELECT c FROM Curso c WHERE LOWER(c.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))")
    List<Curso> findByNombreContainingIgnoreCase(@Param("nombre") String nombre);

    /**
     * Busca cursos por fecha de inicio exacta
     * @param fechaInicio Fecha de inicio a buscar
     * @return Lista de cursos con esa fecha de inicio
     */
    List<Curso> findByFechaInicio(LocalDate fechaInicio);
}

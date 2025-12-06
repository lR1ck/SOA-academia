package com.uv.academico.sistema_cursos_rest.exception;

/**
 * Excepción personalizada para recursos no encontrados
 * Se lanza cuando un curso no existe en la base de datos
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String mensaje) {
        super(mensaje);
    }

    public ResourceNotFoundException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

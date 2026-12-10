package com.example.excepcion;

/**
 * Excepcion no verificada para errores de acceso a base de datos en la capa DAO.
 */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String message, Throwable cause) {
        super(message, cause);
    }
}

package com.example.excepcion;

/**
 * Excepcion lanzada cuando se intenta registrar o actualizar un correo ya existente.
 */
public class EmailDuplicadoException extends RuntimeException {

    public EmailDuplicadoException(String email) {
        super("Ya existe un usuario registrado con el correo: " + email);
    }
}

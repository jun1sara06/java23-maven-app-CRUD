package com.example;

/**
 * Excepción lanzada cuando no se encuentra un usuario por su identificador.
 */
public class UsuarioNoEncontradoException extends RuntimeException {

    public UsuarioNoEncontradoException(Long id) {
        super("No se encontró el usuario con id: " + id);
    }

    public UsuarioNoEncontradoException(String message) {
        super(message);
    }
}

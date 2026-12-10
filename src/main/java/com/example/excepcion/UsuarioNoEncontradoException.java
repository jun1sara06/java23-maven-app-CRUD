package com.example.excepcion;

/**
 * Excepcion lanzada cuando no se encuentra un usuario por su identificador o correo.
 */
public class UsuarioNoEncontradoException extends RuntimeException {

    public UsuarioNoEncontradoException(Long id) {
        super("No se encontro el usuario con id: " + id);
    }

    public UsuarioNoEncontradoException(String message) {
        super(message);
    }
}

package com.example.dao;

import com.example.modelo.Usuario;

import java.util.Optional;

/**
 * Contrato DAO especifico para {@link Usuario}.
 * Extiende {@link CrudDao} y agrega consultas de dominio propias del usuario.
 */
public interface UsuarioDao extends CrudDao<Usuario, Long> {

    /**
     * Busca un usuario por su correo electronico.
     */
    Optional<Usuario> findByEmail(String email);
}

package com.example;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos (DAO) para la entidad {@link Usuario}.
 * Permite desacoplar la lógica de negocio de la persistencia y simularla fácilmente con Mockito.
 */
public interface UsuarioDao {

    /**
     * Guarda un nuevo usuario (asignando un id si es nulo) o actualiza uno existente.
     */
    Usuario save(Usuario usuario);

    /**
     * Busca un usuario por su identificador.
     */
    Optional<Usuario> findById(Long id);

    /**
     * Busca un usuario por su correo electrónico.
     */
    Optional<Usuario> findByEmail(String email);

    /**
     * Devuelve todos los usuarios almacenados.
     */
    List<Usuario> findAll();

    /**
     * Indica si existe un usuario con el identificador dado.
     */
    boolean existsById(Long id);

    /**
     * Elimina un usuario por su identificador.
     *
     * @return {@code true} si existía y fue eliminado; {@code false} en caso contrario.
     */
    boolean deleteById(Long id);
}

package com.example.dao;

import java.util.List;
import java.util.Optional;

/**
 * Contrato generico base para operaciones CRUD de acceso a datos.
 *
 * @param <T>  tipo de entidad
 * @param <ID> tipo del identificador unico
 */
public interface CrudDao<T, ID> {

    T save(T entidad);

    Optional<T> findById(ID id);

    List<T> findAll();

    boolean existsById(ID id);

    boolean deleteById(ID id);
}

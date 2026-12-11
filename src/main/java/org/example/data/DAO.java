package org.example.data;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz genérica con las operaciones CRUD.
 */
public interface DAO<T> {
    Optional<T> findById(Long id);
    List<T> findAll();
    T save(T obj);
    void update(T entity);
    void deleteById(Long id);
}

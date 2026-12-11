package org.example.repositories;

import java.util.List;
import java.util.Optional;

/**
 * Contrato genérico de acceso a datos.
 * No conoce las transacciones: solo define el CRUD.
 */
public interface Repository<T,ID> {
    Optional<T> findById(ID id);
    List<T> findAll();
    T save(T entity);
    void delete(T entity);
}

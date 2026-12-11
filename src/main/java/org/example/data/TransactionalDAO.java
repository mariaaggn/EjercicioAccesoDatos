package org.example.data;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

/**
 * DAO para usar dentro de una transacción: cada método tiene una versión
 * que recibe la Connection de la transacción.
 */
public interface TransactionalDAO<T> {
    Optional<T> findById(Long id);
    Optional<T> findById(Connection conn, Long id);

    List<T> findAll();
    List<T> findAll(Connection conn);

    T save(T obj);
    T save(Connection conn, T obj);

    void update(T entity);
    void update(Connection conn, T entity);

    void deleteById(Long id);
    void deleteById(Connection conn, Long id);
}

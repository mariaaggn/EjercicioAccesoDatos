package org.example.repositories;

import org.example.models.Mascota;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de Mascota sobre Hibernate.
 * Usa getCurrentSession(); NO abre ni cierra transacciones: eso lo hace el servicio.
 */
public class MascotaRepository implements Repository<Mascota,Integer> {

    private final SessionFactory sessionFactory;

    public MascotaRepository(SessionFactory sf){
        this.sessionFactory = sf;
    }

    @Override
    public Optional<Mascota> findById(Integer id) {
        return Optional.ofNullable(
                this.sessionFactory
                        .getCurrentSession()
                        .find(Mascota.class,id)
        );
    }

    @Override
    public List<Mascota> findAll() {
        return this.sessionFactory.getCurrentSession()
                .createQuery("FROM Mascota", Mascota.class)
                .getResultList();
    }

    @Override
    public Mascota save(Mascota entity) {
        Session session = this.sessionFactory.getCurrentSession();

        boolean existe = entity.getId() != null
                && session.find(Mascota.class, entity.getId()) != null;

        if (existe) {
            return session.merge(entity);
        }

        session.persist(entity);
        return entity;
    }

    @Override
    public void delete(Mascota entity) {
        this.sessionFactory.getCurrentSession().remove(entity);
    }

    /** Busca una mascota por id con todas sus visitas ya cargadas. */
    public Optional<Mascota> findByIdConVisitas(Integer id) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("FROM Mascota m LEFT JOIN FETCH m.visitas WHERE m.id = :id", Mascota.class)
                .setParameter("id", id)
                .uniqueResultOptional();
    }
}

package org.example.services;

import org.example.models.Mascota;
import org.example.models.Visita;
import org.example.repositories.MascotaRepository;
import org.example.repositories.VisitaRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class HibernateService {

    private final SessionFactory sf;
    private final MascotaRepository mRepo;
    private final VisitaRepository vRepo;

    public HibernateService(SessionFactory sf, MascotaRepository mascotaRepository,
                            VisitaRepository visitaRepository) {
        this.sf = sf;
        this.mRepo = mascotaRepository;
        this.vRepo = visitaRepository;
    }

    /**
     * H6. Guarda una mascota nueva junto con sus visitas en una sola transacción.
     *
     * @param mascota mascota nueva con sus visitas
     * @return mensaje con la mascota guardada
     */
    public String guardarMascotaConVisitas(Mascota mascota) {

        if (mascota == null) {
            throw new IllegalArgumentException("La mascota no puede ser nula");
        }
        if (mascota.getNombre() == null || mascota.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }

        mascota.setNombre(mascota.getNombre().trim());

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            for (Visita visita : mascota.getVisitas()) {
                if (mascota.getUltimaVisita() == null
                        || visita.getFecha().isAfter(mascota.getUltimaVisita())) {
                    mascota.setUltimaVisita(visita.getFecha());
                }
            }

            Mascota guardada = mRepo.save(mascota);

            tx.commit();
            return "Mascota guardada con id " + guardada.getId() + " : " + guardada;

        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * H7. Devuelve la ficha completa de una mascota con todas sus visitas.
     *
     * @param id id de la mascota
     * @return la mascota con sus visitas cargadas
     */
    public Mascota buscarFichaCompleta(Integer id) {

        if (id == null) {
            throw new IllegalArgumentException("El id no puede ser nulo");
        }

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Optional<Mascota> opt = mRepo.findByIdConVisitas(id);
            if (opt.isEmpty()) {
                throw new IllegalArgumentException("No existe la mascota con id: " + id);
            }

            tx.commit();
            return opt.get();

        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * H8. Pasa una visita de su mascota original a otra mascota.
     *
     * @param idVisita         id de la visita a mover
     * @param idMascotaDestino id de la mascota que recibe la visita
     * @return mensaje con la visita movida
     */
    public String moverVisita(Integer idVisita, Integer idMascotaDestino) {

        if (idVisita == null || idMascotaDestino == null) {
            throw new IllegalArgumentException("Los ids no pueden ser nulos");
        }

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Optional<Visita> optVisita = vRepo.findById(idVisita);
            if (optVisita.isEmpty()) {
                throw new IllegalArgumentException("No existe la visita con id: " + idVisita);
            }

            Optional<Mascota> optDestino = mRepo.findById(idMascotaDestino);
            if (optDestino.isEmpty()) {
                throw new IllegalArgumentException("No existe la mascota con id: " + idMascotaDestino);
            }

            Visita visita = optVisita.get();
            Mascota original = visita.getMascota();
            Mascota destino = optDestino.get();

            original.removeVisita(visita);
            destino.addVisita(visita);

            recalcularUltimaVisita(original);
            recalcularUltimaVisita(destino);

            tx.commit();
            return "Visita movida de " + original.getNombre() + " a " + destino.getNombre() + " : " + visita;

        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * H9. Lista las visitas cuyo importe supera el importe dado,
     * ordenadas de mayor a menor importe.
     *
     * @param importeMinimo importe que tienen que superar
     * @return visitas encontradas (cada una con su mascota)
     */
    public List<Visita> visitasCaras(BigDecimal importeMinimo) {

        if (importeMinimo == null) {
            throw new IllegalArgumentException("El importe no puede ser nulo");
        }

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            List<Visita> visitas = vRepo.findByImporteMayorQue(importeMinimo);

            tx.commit();
            return visitas;

        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    private void recalcularUltimaVisita(Mascota mascota) {
        mascota.setUltimaVisita(null);
        for (Visita visita : mascota.getVisitas()) {
            if (mascota.getUltimaVisita() == null
                    || visita.getFecha().isAfter(mascota.getUltimaVisita())) {
                mascota.setUltimaVisita(visita.getFecha());
            }
        }
    }
}

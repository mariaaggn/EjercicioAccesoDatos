package org.example.services;

import org.example.models.Mascota;
import org.example.models.Visita;
import org.example.repositories.MascotaRepository;
import org.example.repositories.VisitaRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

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
}

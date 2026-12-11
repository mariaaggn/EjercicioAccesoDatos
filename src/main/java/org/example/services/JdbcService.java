package org.example.services;

import org.example.data.DAO;
import org.example.data.MascotaJdbcDAO;
import org.example.models.MascotaJdbc;
import org.example.models.MascotaJson;
import org.example.models.VisitaJdbc;
import org.example.models.VisitaJson;

import java.util.List;

public class JdbcService {

    private MascotaJdbcDAO mascotaDAO;
    private DAO<VisitaJdbc> visitaDAO;

    public JdbcService(MascotaJdbcDAO mascotaDAO, DAO<VisitaJdbc> visitaDAO) {
        this.mascotaDAO = mascotaDAO;
        this.visitaDAO = visitaDAO;
    }

    /**
     * H3. Importa a la base de datos las mascotas del JSON (con sus visitas)
     * que no existan todavía (mismo nombre y mismo dueño).
     *
     * @param mascotas mascotas leídas del JSON
     * @return número de mascotas insertadas
     */
    public int importarMascotas(List<MascotaJson> mascotas) {

        if (mascotas == null || mascotas.isEmpty()) {
            System.out.println("No hay mascotas para importar");
            return 0;
        }

        int insertadas = 0;

        for (MascotaJson mascotaJson : mascotas) {
            // Si ya existe una con el mismo nombre y dueño, no se inserta
            if (mascotaDAO.findByNombreAndDueno(mascotaJson.getNombre(), mascotaJson.getNombreDueno()).isPresent()) {
                continue;
            }

            MascotaJdbc mascota = new MascotaJdbc();
            mascota.setNombre(mascotaJson.getNombre());
            mascota.setEspecie(mascotaJson.getEspecie());
            mascota.setFechaNacimiento(mascotaJson.getFechaNacimiento());
            mascota.setNombreDueno(mascotaJson.getNombreDueno());

            // La última visita es la fecha más reciente de sus visitas
            for (VisitaJson visitaJson : mascotaJson.getVisitas()) {
                if (mascota.getUltimaVisita() == null
                        || visitaJson.getFecha().isAfter(mascota.getUltimaVisita())) {
                    mascota.setUltimaVisita(visitaJson.getFecha());
                }
            }

            // Se guarda la mascota y con su id generado se guardan sus visitas
            mascotaDAO.save(mascota);

            for (VisitaJson visitaJson : mascotaJson.getVisitas()) {
                VisitaJdbc visita = new VisitaJdbc();
                visita.setFecha(visitaJson.getFecha());
                visita.setMotivo(visitaJson.getMotivo());
                visita.setImporte(visitaJson.getImporte());
                visita.setMascotaId(mascota.getId());
                visitaDAO.save(visita);
            }

            insertadas++;
        }

        return insertadas;
    }
}

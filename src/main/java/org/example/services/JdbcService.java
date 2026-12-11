package org.example.services;

import org.example.data.DAO;
import org.example.data.MascotaJdbcDAO;
import org.example.data.MascotaJdbcTransactionalDAO;
import org.example.data.TransactionalDAO;
import org.example.data.VisitaJdbcTransactionalDAO;
import org.example.models.MascotaJdbc;
import org.example.models.MascotaJson;
import org.example.models.VisitaJdbc;
import org.example.models.VisitaJson;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class JdbcService {

    private DataSource ds;
    private MascotaJdbcDAO mascotaDAO;
    private DAO<VisitaJdbc> visitaDAO;

    public JdbcService(DataSource ds, MascotaJdbcDAO mascotaDAO, DAO<VisitaJdbc> visitaDAO) {
        this.ds = ds;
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
            if (mascotaDAO.findByNombreAndDueno(mascotaJson.getNombre(), mascotaJson.getNombreDueno()).isPresent()) {
                continue;
            }

            MascotaJdbc mascota = new MascotaJdbc();
            mascota.setNombre(mascotaJson.getNombre());
            mascota.setEspecie(mascotaJson.getEspecie());
            mascota.setFechaNacimiento(mascotaJson.getFechaNacimiento());
            mascota.setNombreDueno(mascotaJson.getNombreDueno());

            for (VisitaJson visitaJson : mascotaJson.getVisitas()) {
                if (mascota.getUltimaVisita() == null
                        || visitaJson.getFecha().isAfter(mascota.getUltimaVisita())) {
                    mascota.setUltimaVisita(visitaJson.getFecha());
                }
            }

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

    /**
     * H4. Registra una visita para una mascota existente y actualiza su ultima_visita.
     * Las dos operaciones van en una transacción: o se hacen las dos o ninguna.
     *
     * @param idMascota id de la mascota
     * @param fecha     fecha de la visita
     * @param motivo    motivo de la visita
     * @param importe   importe de la visita
     */
    public void registrarVisita(Long idMascota, LocalDate fecha, String motivo, BigDecimal importe) {

        if (idMascota == null || fecha == null || importe == null) {
            System.out.println("Faltan datos de la visita");
            return;
        }

        try {
            executeTransaction(conn -> {
                TransactionalDAO<MascotaJdbc> mascotaTxDAO = new MascotaJdbcTransactionalDAO(conn);
                TransactionalDAO<VisitaJdbc> visitaTxDAO = new VisitaJdbcTransactionalDAO(conn);

                var opt = mascotaTxDAO.findById(conn, idMascota);
                if (opt.isEmpty()) {
                    throw new IllegalStateException("No existe la mascota con id: " + idMascota);
                }

                VisitaJdbc visita = new VisitaJdbc();
                visita.setFecha(fecha);
                visita.setMotivo(motivo);
                visita.setImporte(importe);
                visita.setMascotaId(idMascota);
                visitaTxDAO.save(conn, visita);

                MascotaJdbc mascota = opt.get();
                mascota.setUltimaVisita(fecha);
                mascotaTxDAO.update(conn, mascota);
            });
            System.out.println("Visita registrada para la mascota con id " + idMascota);
        } catch (IllegalStateException e) {
            System.out.println("No se registró la visita. " + e.getMessage());
        }
    }

    /**
     * H5. Devuelve el importe total facturado por cada mascota.
     *
     * @return cada mascota con su importe total
     */
    public Map<MascotaJdbc, BigDecimal> facturacionPorMascota() {
        return mascotaDAO.facturacionPorMascota();
    }

    /**
     * Ejecuta las operaciones en una transacción: commit si todo va bien,
     * rollback si algo falla.
     */
    public void executeTransaction(Consumer<Connection> action) {
        try (Connection conn = ds.getConnection()) {
            conn.setAutoCommit(false);
            try {
                action.accept(conn);
                conn.commit();
            } catch (RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

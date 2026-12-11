package org.example.data;

import org.example.models.MascotaJdbc;

import javax.sql.DataSource;
import java.sql.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * DAO de MascotaJdbc con JDBC sobre la tabla mascota.
 */
public class MascotaJdbcDAO implements DAO<MascotaJdbc> {

    private DataSource ds;

    public MascotaJdbcDAO(DataSource ds){
        this.ds = ds;
    }

    @Override
    public Optional<MascotaJdbc> findById(Long id) {
        String sql = "select * from mascota where id=?";

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setLong(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return Optional.ofNullable(mapper(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    @Override
    public List<MascotaJdbc> findAll() {
        String sql = "select * from mascota";
        List<MascotaJdbc> mascotas = new ArrayList<>();

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                mascotas.add(mapper(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return mascotas;
    }

    @Override
    public MascotaJdbc save(MascotaJdbc obj) {
        String sql = "insert into mascota (nombre, especie, fecha_nacimiento, nombre_dueno, ultima_visita) " +
                     "VALUES (?,?,?,?,?)";

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, obj.getNombre());
            pst.setString(2, obj.getEspecie());
            pst.setObject(3, obj.getFechaNacimiento());
            pst.setString(4, obj.getNombreDueno());
            pst.setObject(5, obj.getUltimaVisita());
            pst.executeUpdate();

            try (ResultSet rs = pst.getGeneratedKeys()) {
                if (rs.next()) {
                    obj.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return obj;
    }

    @Override
    public void update(MascotaJdbc entity) {
        String sql = "update mascota set nombre=?, especie=?, fecha_nacimiento=?, nombre_dueno=?, ultima_visita=? where id=?";

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, entity.getNombre());
            pst.setString(2, entity.getEspecie());
            pst.setObject(3, entity.getFechaNacimiento());
            pst.setString(4, entity.getNombreDueno());
            pst.setObject(5, entity.getUltimaVisita());
            pst.setLong(6, entity.getId());
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "delete from mascota where id=?";

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setLong(1, id);
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Busca una mascota por su nombre y el nombre de su dueño.
     *
     * @param nombre      nombre de la mascota
     * @param nombreDueno nombre del dueño
     * @return la mascota si existe
     */
    public Optional<MascotaJdbc> findByNombreAndDueno(String nombre, String nombreDueno) {
        String sql = "select * from mascota where nombre=? and nombre_dueno=?";

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, nombre);
            pst.setString(2, nombreDueno);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return Optional.ofNullable(mapper(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    /**
     * Importe total facturado por cada mascota (0 si no tiene visitas).
     *
     * @return cada mascota con su importe total
     */
    public Map<MascotaJdbc, BigDecimal> facturacionPorMascota() {
        String sql = "select m.*, coalesce(sum(v.importe), 0) as total " +
                     "from mascota m left join visita v on v.mascota_id = m.id " +
                     "group by m.id order by m.id";
        Map<MascotaJdbc, BigDecimal> facturacion = new LinkedHashMap<>();

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                facturacion.put(mapper(rs), rs.getBigDecimal("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return facturacion;
    }

    /* Métodos auxiliares */

    public static MascotaJdbc mapper(ResultSet rs) throws SQLException {
        MascotaJdbc mascota = new MascotaJdbc();
        mascota.setId(rs.getLong("id"));
        mascota.setNombre(rs.getString("nombre"));
        mascota.setEspecie(rs.getString("especie"));
        mascota.setFechaNacimiento(rs.getObject("fecha_nacimiento", LocalDate.class));
        mascota.setNombreDueno(rs.getString("nombre_dueno"));
        mascota.setUltimaVisita(rs.getObject("ultima_visita", LocalDate.class));
        return mascota;
    }
}

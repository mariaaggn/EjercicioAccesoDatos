package org.example.data;

import org.example.models.VisitaJdbc;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO de VisitaJdbc con JDBC sobre la tabla visita.
 */
public class VisitaJdbcDAO implements DAO<VisitaJdbc> {

    private DataSource ds;

    public VisitaJdbcDAO(DataSource ds){
        this.ds = ds;
    }

    @Override
    public Optional<VisitaJdbc> findById(Long id) {
        String sql = "select * from visita where id=?";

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
    public List<VisitaJdbc> findAll() {
        String sql = "select * from visita";
        List<VisitaJdbc> visitas = new ArrayList<>();

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                visitas.add(mapper(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return visitas;
    }

    @Override
    public VisitaJdbc save(VisitaJdbc obj) {
        String sql = "insert into visita (fecha, motivo, importe, mascota_id) " +
                     "VALUES (?,?,?,?)";

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setObject(1, obj.getFecha());
            pst.setString(2, obj.getMotivo());
            pst.setBigDecimal(3, obj.getImporte());
            pst.setLong(4, obj.getMascotaId());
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
    public void update(VisitaJdbc entity) {
        String sql = "update visita set fecha=?, motivo=?, importe=?, mascota_id=? where id=?";

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setObject(1, entity.getFecha());
            pst.setString(2, entity.getMotivo());
            pst.setBigDecimal(3, entity.getImporte());
            pst.setLong(4, entity.getMascotaId());
            pst.setLong(5, entity.getId());
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "delete from visita where id=?";

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setLong(1, id);
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /* Métodos auxiliares */

    public static VisitaJdbc mapper(ResultSet rs) throws SQLException {
        VisitaJdbc visita = new VisitaJdbc();
        visita.setId(rs.getLong("id"));
        visita.setFecha(rs.getObject("fecha", LocalDate.class));
        visita.setMotivo(rs.getString("motivo"));
        visita.setImporte(rs.getBigDecimal("importe"));
        visita.setMascotaId(rs.getLong("mascota_id"));
        return visita;
    }
}

package org.example.data;

import org.example.models.VisitaJdbc;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO transaccional de VisitaJdbc.
 * Los métodos con Connection no cierran la conexión ni hacen commit/rollback.
 */
public class VisitaJdbcTransactionalDAO implements TransactionalDAO<VisitaJdbc> {

    private DataSource ds;
    private Connection connection;

    public VisitaJdbcTransactionalDAO(DataSource ds) {
        this.ds = ds;
        this.connection = null;
    }

    public VisitaJdbcTransactionalDAO(Connection connection) {
        this.ds = null;
        this.connection = connection;
    }

    @Override
    public Optional<VisitaJdbc> findById(Long id) {
        if (connection != null) {
            return findById(connection, id);
        }
        try (Connection conn = ds.getConnection()) {
            return findById(conn, id);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<VisitaJdbc> findById(Connection conn, Long id) {
        String sql = "select * from visita where id=?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setLong(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return Optional.ofNullable(VisitaJdbcDAO.mapper(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    @Override
    public List<VisitaJdbc> findAll() {
        if (connection != null) {
            return findAll(connection);
        }
        try (Connection conn = ds.getConnection()) {
            return findAll(conn);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<VisitaJdbc> findAll(Connection conn) {
        String sql = "select * from visita";
        List<VisitaJdbc> visitas = new ArrayList<>();

        try (PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                visitas.add(VisitaJdbcDAO.mapper(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return visitas;
    }

    @Override
    public VisitaJdbc save(VisitaJdbc obj) {
        if (connection != null) {
            return save(connection, obj);
        }
        try (Connection conn = ds.getConnection()) {
            return save(conn, obj);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public VisitaJdbc save(Connection conn, VisitaJdbc obj) {
        String sql = "insert into visita (fecha, motivo, importe, mascota_id) " +
                     "VALUES (?,?,?,?)";

        try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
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
        if (connection != null) {
            update(connection, entity);
            return;
        }
        try (Connection conn = ds.getConnection()) {
            update(conn, entity);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Connection conn, VisitaJdbc entity) {
        String sql = "update visita set fecha=?, motivo=?, importe=?, mascota_id=? where id=?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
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
        if (connection != null) {
            deleteById(connection, id);
            return;
        }
        try (Connection conn = ds.getConnection()) {
            deleteById(conn, id);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteById(Connection conn, Long id) {
        String sql = "delete from visita where id=?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setLong(1, id);
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

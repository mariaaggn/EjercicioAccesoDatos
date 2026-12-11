package org.example.data;

import org.example.models.MascotaJdbc;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO transaccional de MascotaJdbc.
 * Los métodos con Connection no cierran la conexión ni hacen commit/rollback.
 */
public class MascotaJdbcTransactionalDAO implements TransactionalDAO<MascotaJdbc> {

    private DataSource ds;
    private Connection connection;

    public MascotaJdbcTransactionalDAO(DataSource ds) {
        this.ds = ds;
        this.connection = null;
    }

    public MascotaJdbcTransactionalDAO(Connection connection) {
        this.ds = null;
        this.connection = connection;
    }

    @Override
    public Optional<MascotaJdbc> findById(Long id) {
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
    public Optional<MascotaJdbc> findById(Connection conn, Long id) {
        String sql = "select * from mascota where id=?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setLong(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return Optional.ofNullable(MascotaJdbcDAO.mapper(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    @Override
    public List<MascotaJdbc> findAll() {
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
    public List<MascotaJdbc> findAll(Connection conn) {
        String sql = "select * from mascota";
        List<MascotaJdbc> mascotas = new ArrayList<>();

        try (PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                mascotas.add(MascotaJdbcDAO.mapper(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return mascotas;
    }

    @Override
    public MascotaJdbc save(MascotaJdbc obj) {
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
    public MascotaJdbc save(Connection conn, MascotaJdbc obj) {
        String sql = "insert into mascota (nombre, especie, fecha_nacimiento, nombre_dueno, ultima_visita) " +
                     "VALUES (?,?,?,?,?)";

        try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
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
    public void update(Connection conn, MascotaJdbc entity) {
        String sql = "update mascota set nombre=?, especie=?, fecha_nacimiento=?, nombre_dueno=?, ultima_visita=? where id=?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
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
        String sql = "delete from mascota where id=?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setLong(1, id);
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

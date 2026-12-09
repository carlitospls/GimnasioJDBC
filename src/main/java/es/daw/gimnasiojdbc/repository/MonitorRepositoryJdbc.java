package es.daw.gimnasiojdbc.repository;

import es.daw.gimnasiojdbc.exception.AccesoDatosException;
import es.daw.gimnasiojdbc.model.Monitor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MonitorRepositoryJdbc implements MonitorRepository {

    private final DataSource dataSource;

    @Override
    public Optional<Monitor> findById(Integer id) {
        String sql = "SELECT id, nombre FROM monitor WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al buscar el monitor " + id, e);
        }
    }

    @Override
    public List<Monitor> findAll() {
        String sql = "SELECT id, nombre FROM monitor ORDER BY nombre";
        List<Monitor> monitores = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                monitores.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al listar los monitores", e);
        }
        return monitores;
    }

    @Override
    public void save(Monitor monitor) {
        String sql = "INSERT INTO monitor (nombre) VALUES (?)";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, monitor.getNombre());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    monitor.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al guardar el monitor", e);
        }
    }

    @Override
    public void update(Monitor monitor) {
        String sql = "UPDATE monitor SET nombre = ? WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, monitor.getNombre());
            ps.setInt(2, monitor.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al actualizar el monitor " + monitor.getId(), e);
        }
    }

    /**
     * Solo borra de la tabla monitor.
     * Sus socios los borra la BD por el ON DELETE CASCADE de schema.sql.
     */
    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM monitor WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al borrar el monitor " + id, e);
        }
    }

    private Monitor mapRow(ResultSet rs) throws SQLException {
        return new Monitor(rs.getInt("id"), rs.getString("nombre"));
    }
}
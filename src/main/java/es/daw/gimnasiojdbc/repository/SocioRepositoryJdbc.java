package es.daw.gimnasiojdbc.repository;

import es.daw.gimnasiojdbc.exception.AccesoDatosException;
import es.daw.gimnasiojdbc.model.Monitor;
import es.daw.gimnasiojdbc.model.Socio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SocioRepositoryJdbc implements SocioRepository {

    /*
     * SELECT común a todas las consultas.
     * Los alias m_id y m_nombre evitan la ambigüedad con el id del socio.
     */
    private static final String SELECT_BASE = """
            SELECT s.id, s.codigo, s.nombre, s.fecha_alta, s.sesiones,
                   m.id AS m_id, m.nombre AS m_nombre
            FROM socio s
            JOIN monitor m ON s.monitor_id = m.id
            """;

    private final DataSource dataSource;


    @Override
    public Optional<Socio> findById(Integer id) {
        String sql = SELECT_BASE + "WHERE s.id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al buscar el socio " + id, e);
        }
    }

    @Override
    public Optional<Socio> findByCodigo(String codigo) {
        String sql = SELECT_BASE + "WHERE s.codigo = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al buscar el socio con código " + codigo, e);
        }
    }

    @Override
    public List<Socio> findAll() {
        String sql = SELECT_BASE + "ORDER BY s.fecha_alta DESC, s.nombre";
        List<Socio> socios = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                socios.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al listar los socios", e);
        }
        return socios;
    }


    @Override
    public void save(Socio socio) {
        String sql = """
                INSERT INTO socio (codigo, nombre, monitor_id, fecha_alta, sesiones)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, socio.getCodigo());
            ps.setString(2, socio.getNombre());
            ps.setInt(3, socio.getMonitor().getId());
            ps.setObject(4, socio.getFechaAlta());   // LocalDate → DATE
            ps.setInt(5, socio.getSesiones());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    socio.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al guardar el socio", e);
        }
    }

    /** El código no se modifica: no aparece en el SET. */
    @Override
    public void update(Socio socio) {
        String sql = """
                UPDATE socio
                SET nombre = ?, monitor_id = ?, fecha_alta = ?, sesiones = ?
                WHERE id = ?
                """;
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, socio.getNombre());
            ps.setInt(2, socio.getMonitor().getId());
            ps.setObject(3, socio.getFechaAlta());
            ps.setInt(4, socio.getSesiones());
            ps.setInt(5, socio.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al actualizar el socio " + socio.getCodigo(), e);
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM socio WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al borrar el socio " + id, e);
        }
    }

    @Override
    public int countByMonitorId(Integer monitorId) {
        String sql = "SELECT COUNT(*) FROM socio WHERE monitor_id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, monitorId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();   // COUNT siempre devuelve una fila
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al contar los socios del monitor " + monitorId, e);
        }
    }

    private Socio mapRow(ResultSet rs) throws SQLException {
        Monitor monitor = new Monitor(rs.getInt("m_id"), rs.getString("m_nombre"));

        return new Socio(
                rs.getInt("id"),
                rs.getString("codigo"),
                rs.getString("nombre"),
                monitor,
                // getObject con el tipo: convierte DATE directamente a LocalDate
                rs.getObject("fecha_alta", LocalDate.class),
                rs.getInt("sesiones"));
    }
}
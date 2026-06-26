package ar.tallerges.modelo.dao;

import ar.tallerges.modelo.Mecanico;
import ar.tallerges.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC del contrato MecanicoDAO sobre la tabla `mecanicos`.
 */
public class MecanicoDAOJdbc implements MecanicoDAO {

    @Override
    public List<Mecanico> listar() throws DAOException {
        String sql = "SELECT id, nombre, especialidad, disponible FROM mecanicos ORDER BY nombre";
        List<Mecanico> mecanicos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                mecanicos.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("No se pudo obtener el listado de mecánicos.", e);
        }
        return mecanicos;
    }

    @Override
    public Mecanico buscarPorId(int id) throws DAOException {
        String sql = "SELECT id, nombre, especialidad, disponible FROM mecanicos WHERE id = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("No se pudo buscar el mecánico con id " + id + ".", e);
        }
    }

    // Traduce una fila del ResultSet en un objeto Mecanico del modelo
    private Mecanico mapear(ResultSet rs) throws SQLException {
        return new Mecanico(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("especialidad"),
                rs.getBoolean("disponible"));
    }
}

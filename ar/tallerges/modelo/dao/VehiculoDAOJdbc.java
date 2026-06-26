package ar.tallerges.modelo.dao;

import ar.tallerges.modelo.Vehiculo;
import ar.tallerges.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC del contrato VehiculoDAO sobre la tabla `vehiculos`.
 */
public class VehiculoDAOJdbc implements VehiculoDAO {

    @Override
    public int insertar(Vehiculo vehiculo) throws DAOException {
        String sql = "INSERT INTO vehiculos (cliente_id, marca, modelo, anio, patente, kilometraje) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, vehiculo.getClienteId());
            ps.setString(2, vehiculo.getMarca());
            ps.setString(3, vehiculo.getModelo());
            ps.setInt(4, vehiculo.getAnio());
            ps.setString(5, vehiculo.getPatente());
            ps.setInt(6, vehiculo.getKilometraje());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    vehiculo.setId(claves.getInt(1));
                }
            }
            return vehiculo.getId();
        } catch (SQLException e) {
            throw new DAOException("No se pudo registrar el vehículo patente '"
                    + vehiculo.getPatente() + "'. Verificá que la patente no esté repetida.", e);
        }
    }

    @Override
    public List<Vehiculo> listarPorCliente(int clienteId) throws DAOException {
        String sql = "SELECT id, cliente_id, marca, modelo, anio, patente, kilometraje "
                   + "FROM vehiculos WHERE cliente_id = ? ORDER BY marca, modelo";
        List<Vehiculo> vehiculos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vehiculos.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("No se pudieron obtener los vehículos del cliente " + clienteId + ".", e);
        }
        return vehiculos;
    }

    @Override
    public Vehiculo buscarPorId(int id) throws DAOException {
        String sql = "SELECT id, cliente_id, marca, modelo, anio, patente, kilometraje "
                   + "FROM vehiculos WHERE id = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("No se pudo buscar el vehículo con id " + id + ".", e);
        }
    }

    // Traduce una fila del ResultSet en un objeto Vehiculo del modelo
    private Vehiculo mapear(ResultSet rs) throws SQLException {
        return new Vehiculo(
                rs.getInt("id"),
                rs.getInt("cliente_id"),
                rs.getString("marca"),
                rs.getString("modelo"),
                rs.getInt("anio"),
                rs.getString("patente"),
                rs.getInt("kilometraje"));
    }
}

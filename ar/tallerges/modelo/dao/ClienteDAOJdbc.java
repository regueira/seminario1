package ar.tallerges.modelo.dao;

import ar.tallerges.modelo.Cliente;
import ar.tallerges.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC del contrato ClienteDAO. Concentra todas las sentencias SQL relativas
 * a la tabla `clientes` y traduce las SQLException de bajo nivel a DAOException de dominio.
 * Cada método obtiene su propia conexión y la cierra en un bloque try-with-resources.
 */
public class ClienteDAOJdbc implements ClienteDAO {

    @Override
    public int insertar(Cliente cliente) throws DAOException {
        String sql = "INSERT INTO clientes (nombre, dni, telefono, email, direccion) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getDni());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getEmail());
            ps.setString(5, cliente.getDireccion());
            ps.executeUpdate();

            // Recupera la clave primaria autogenerada por MySQL y la asigna al objeto
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    cliente.setId(claves.getInt(1));
                }
            }
            return cliente.getId();
        } catch (SQLException e) {
            throw new DAOException("No se pudo registrar el cliente '" + cliente.getNombre()
                    + "'. Verificá que el DNI no esté repetido.", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws DAOException {
        String sql = "UPDATE clientes SET nombre = ?, telefono = ?, email = ?, direccion = ? "
                   + "WHERE id = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getEmail());
            ps.setString(4, cliente.getDireccion());
            ps.setInt(5, cliente.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("No se pudo actualizar el cliente con id " + cliente.getId() + ".", e);
        }
    }

    @Override
    public List<Cliente> listar() throws DAOException {
        String sql = "SELECT id, nombre, dni, telefono, email, direccion, activo "
                   + "FROM clientes WHERE activo = TRUE ORDER BY nombre";
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("No se pudo obtener el listado de clientes.", e);
        }
        return clientes;
    }

    @Override
    public Cliente buscarPorId(int id) throws DAOException {
        String sql = "SELECT id, nombre, dni, telefono, email, direccion, activo "
                   + "FROM clientes WHERE id = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("No se pudo buscar el cliente con id " + id + ".", e);
        }
    }

    @Override
    public Cliente buscarPorDni(String dni) throws DAOException {
        String sql = "SELECT id, nombre, dni, telefono, email, direccion, activo "
                   + "FROM clientes WHERE dni = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("No se pudo buscar el cliente con DNI " + dni + ".", e);
        }
    }

    // Traduce una fila del ResultSet en un objeto Cliente del modelo
    private Cliente mapear(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("dni"),
                rs.getString("telefono"),
                rs.getString("email"),
                rs.getString("direccion"));
        cliente.setActivo(rs.getBoolean("activo"));
        return cliente;
    }
}

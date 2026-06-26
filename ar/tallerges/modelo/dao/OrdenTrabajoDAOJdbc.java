package ar.tallerges.modelo.dao;

import ar.tallerges.modelo.EstadoOrden;
import ar.tallerges.modelo.Mecanico;
import ar.tallerges.modelo.OrdenTrabajo;
import ar.tallerges.modelo.Vehiculo;
import ar.tallerges.util.ConexionBD;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC del contrato OrdenTrabajoDAO sobre la tabla `ordenes_trabajo`.
 * El listado resuelve mediante un JOIN los datos del vehículo y del mecánico asociados a cada
 * orden, reconstruyendo el grafo de objetos del dominio.
 */
public class OrdenTrabajoDAOJdbc implements OrdenTrabajoDAO {

    // Consulta base que une la orden con su vehículo y su mecánico (mecánico opcional)
    private static final String SELECT_BASE =
            "SELECT o.id, o.numero, o.fecha_ingreso, o.fecha_estimada_entrega, "
          + "       o.descripcion_problema, o.estado, "
          + "       v.id AS v_id, v.cliente_id, v.marca, v.modelo, v.anio, v.patente, v.kilometraje, "
          + "       m.id AS m_id, m.nombre AS m_nombre, m.especialidad, m.disponible "
          + "  FROM ordenes_trabajo o "
          + "  JOIN vehiculos v ON v.id = o.vehiculo_id "
          + "  LEFT JOIN mecanicos m ON m.id = o.mecanico_id ";

    @Override
    public int insertar(OrdenTrabajo orden) throws DAOException {
        String sql = "INSERT INTO ordenes_trabajo "
                   + "(numero, vehiculo_id, mecanico_id, fecha_ingreso, fecha_estimada_entrega, "
                   + " descripcion_problema, estado) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, orden.getNumero());
            ps.setInt(2, orden.getVehiculo().getId());
            if (orden.getMecanico() != null) {
                ps.setInt(3, orden.getMecanico().getId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setDate(4, Date.valueOf(orden.getFechaIngreso()));
            if (orden.getFechaEstimadaEntrega() != null && !orden.getFechaEstimadaEntrega().isEmpty()) {
                ps.setDate(5, Date.valueOf(orden.getFechaEstimadaEntrega()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setString(6, orden.getDescripcionProblema());
            ps.setString(7, orden.getEstado().name());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    orden.setId(claves.getInt(1));
                }
            }
            return orden.getId();
        } catch (SQLException e) {
            throw new DAOException("No se pudo registrar la orden '" + orden.getNumero() + "'.", e);
        }
    }

    @Override
    public void actualizarEstado(OrdenTrabajo orden) throws DAOException {
        String sql = "UPDATE ordenes_trabajo SET estado = ? WHERE id = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, orden.getEstado().name());
            ps.setInt(2, orden.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("No se pudo actualizar el estado de la orden '"
                    + orden.getNumero() + "'.", e);
        }
    }

    @Override
    public List<OrdenTrabajo> listar() throws DAOException {
        String sql = SELECT_BASE + " ORDER BY o.fecha_ingreso DESC";
        List<OrdenTrabajo> ordenes = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ordenes.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("No se pudo obtener el listado de órdenes.", e);
        }
        return ordenes;
    }

    @Override
    public OrdenTrabajo buscarPorNumero(String numero) throws DAOException {
        String sql = SELECT_BASE + " WHERE o.numero = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("No se pudo buscar la orden '" + numero + "'.", e);
        }
    }

    @Override
    public int siguienteNumero() throws DAOException {
        // Toma el mayor sufijo numérico usado (ORD-NNNN) y le suma uno
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(numero, 5) AS UNSIGNED)), 0) + 1 AS proximo "
                   + "FROM ordenes_trabajo";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt("proximo") : 1;
        } catch (SQLException e) {
            throw new DAOException("No se pudo calcular el próximo número de orden.", e);
        }
    }

    @Override
    public int[] contarPorEstado() throws DAOException {
        // El arreglo se indexa por el ordinal del enum: acceso directo por posición
        int[] conteos = new int[EstadoOrden.values().length];
        String sql = "SELECT estado, COUNT(*) AS cantidad FROM ordenes_trabajo GROUP BY estado";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                EstadoOrden estado = EstadoOrden.valueOf(rs.getString("estado"));
                conteos[estado.ordinal()] = rs.getInt("cantidad");
            }
        } catch (SQLException e) {
            throw new DAOException("No se pudo calcular el resumen de órdenes por estado.", e);
        }
        return conteos;
    }

    // Reconstruye una OrdenTrabajo y su grafo (vehículo y mecánico) a partir de una fila del JOIN
    private OrdenTrabajo mapear(ResultSet rs) throws SQLException {
        Vehiculo vehiculo = new Vehiculo(
                rs.getInt("v_id"),
                rs.getInt("cliente_id"),
                rs.getString("marca"),
                rs.getString("modelo"),
                rs.getInt("anio"),
                rs.getString("patente"),
                rs.getInt("kilometraje"));

        Mecanico mecanico = null;
        int mecanicoId = rs.getInt("m_id");
        if (!rs.wasNull()) {
            mecanico = new Mecanico(
                    mecanicoId,
                    rs.getString("m_nombre"),
                    rs.getString("especialidad"),
                    rs.getBoolean("disponible"));
        }

        OrdenTrabajo orden = new OrdenTrabajo(
                rs.getInt("id"),
                rs.getString("numero"),
                vehiculo,
                mecanico,
                rs.getString("descripcion_problema"),
                rs.getString("fecha_ingreso"));
        orden.setEstado(EstadoOrden.valueOf(rs.getString("estado")));
        Date estimada = rs.getDate("fecha_estimada_entrega");
        if (estimada != null) {
            orden.setFechaEstimadaEntrega(estimada.toString());
        }
        return orden;
    }
}

package ar.tallerges.modelo.dao;

import ar.tallerges.modelo.DetallePresupuesto;
import ar.tallerges.modelo.ItemCatalogo;
import ar.tallerges.modelo.Presupuesto;
import ar.tallerges.modelo.Repuesto;
import ar.tallerges.modelo.Servicio;
import ar.tallerges.modelo.TipoItem;
import ar.tallerges.util.ConexionBD;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC del contrato PresupuestoDAO. La inserción de un presupuesto y sus líneas
 * de detalle se realiza dentro de una transacción: si falla la inserción de cualquier detalle,
 * se revierte (rollback) el alta del presupuesto completo, preservando la integridad de los datos.
 */
public class PresupuestoDAOJdbc implements PresupuestoDAO {

    @Override
    public int insertar(Presupuesto presupuesto) throws DAOException {
        String sqlPresupuesto = "INSERT INTO presupuestos (numero, orden_id, fecha, total, aprobado) "
                              + "VALUES (?, ?, ?, ?, ?)";
        String sqlDetalle = "INSERT INTO detalles_presupuesto (presupuesto_id, item_id, cantidad, precio_unitario) "
                          + "VALUES (?, ?, ?, ?)";

        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            conexion.setAutoCommit(false);   // inicio de la transacción

            try (PreparedStatement ps = conexion.prepareStatement(sqlPresupuesto, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, presupuesto.getNumero());
                ps.setInt(2, presupuesto.getOrdenId());
                ps.setDate(3, Date.valueOf(presupuesto.getFecha()));
                ps.setDouble(4, presupuesto.calcularTotal());
                ps.setBoolean(5, presupuesto.isAprobado());
                ps.executeUpdate();

                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) {
                        presupuesto.setId(claves.getInt(1));
                    }
                }
            }

            try (PreparedStatement ps = conexion.prepareStatement(sqlDetalle)) {
                for (DetallePresupuesto detalle : presupuesto.getDetalles()) {
                    ps.setInt(1, presupuesto.getId());
                    ps.setInt(2, detalle.getItem().getId());
                    ps.setInt(3, detalle.getCantidad());
                    ps.setDouble(4, detalle.getPrecioUnitario());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            conexion.commit();             // confirma la transacción completa
            return presupuesto.getId();

        } catch (SQLException e) {
            revertir(conexion);
            throw new DAOException("No se pudo registrar el presupuesto '"
                    + presupuesto.getNumero() + "'. La operación se revirtió.", e);
        } finally {
            restaurarYCerrar(conexion);
        }
    }

    @Override
    public void actualizar(Presupuesto presupuesto) throws DAOException {
        String sqlPresupuesto = "UPDATE presupuestos SET total = ?, aprobado = ? WHERE id = ?";
        String sqlBorrarDetalles = "DELETE FROM detalles_presupuesto WHERE presupuesto_id = ?";
        String sqlDetalle = "INSERT INTO detalles_presupuesto (presupuesto_id, item_id, cantidad, precio_unitario) "
                          + "VALUES (?, ?, ?, ?)";

        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            conexion.setAutoCommit(false);   // inicio de la transacción

            // 1) Actualiza el encabezado (total recalculado y estado)
            try (PreparedStatement ps = conexion.prepareStatement(sqlPresupuesto)) {
                ps.setDouble(1, presupuesto.calcularTotal());
                ps.setBoolean(2, presupuesto.isAprobado());
                ps.setInt(3, presupuesto.getId());
                ps.executeUpdate();
            }

            // 2) Borra las líneas anteriores y reinserta las actuales (reemplazo completo del detalle)
            try (PreparedStatement ps = conexion.prepareStatement(sqlBorrarDetalles)) {
                ps.setInt(1, presupuesto.getId());
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conexion.prepareStatement(sqlDetalle)) {
                for (DetallePresupuesto detalle : presupuesto.getDetalles()) {
                    ps.setInt(1, presupuesto.getId());
                    ps.setInt(2, detalle.getItem().getId());
                    ps.setInt(3, detalle.getCantidad());
                    ps.setDouble(4, detalle.getPrecioUnitario());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            conexion.commit();             // confirma la transacción completa

        } catch (SQLException e) {
            revertir(conexion);
            throw new DAOException("No se pudo actualizar el presupuesto '"
                    + presupuesto.getNumero() + "'. La operación se revirtió.", e);
        } finally {
            restaurarYCerrar(conexion);
        }
    }

    @Override
    public void actualizarEstado(int presupuestoId, boolean aprobado) throws DAOException {
        String sql = "UPDATE presupuestos SET aprobado = ? WHERE id = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setBoolean(1, aprobado);
            ps.setInt(2, presupuestoId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("No se pudo actualizar el estado del presupuesto " + presupuestoId + ".", e);
        }
    }

    @Override
    public void eliminar(int presupuestoId) throws DAOException {
        // Los detalles se eliminan automáticamente por la restricción ON DELETE CASCADE
        String sql = "DELETE FROM presupuestos WHERE id = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, presupuestoId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("No se pudo eliminar el presupuesto " + presupuestoId + ".", e);
        }
    }

    @Override
    public List<Presupuesto> buscarPorOrden(int ordenId) throws DAOException {
        String sql = "SELECT id, numero, orden_id, fecha, total, aprobado "
                   + "FROM presupuestos WHERE orden_id = ? ORDER BY fecha";
        List<Presupuesto> presupuestos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, ordenId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Presupuesto presupuesto = new Presupuesto(
                            rs.getInt("id"),
                            rs.getString("numero"),
                            rs.getInt("orden_id"),
                            rs.getDate("fecha").toString());
                    presupuesto.setAprobado(rs.getBoolean("aprobado"));
                    cargarDetalles(conexion, presupuesto);
                    presupuestos.add(presupuesto);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("No se pudieron obtener los presupuestos de la orden " + ordenId + ".", e);
        }
        return presupuestos;
    }

    @Override
    public int siguienteNumero() throws DAOException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(numero, 5) AS UNSIGNED)), 0) + 1 AS proximo "
                   + "FROM presupuestos";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt("proximo") : 1;
        } catch (SQLException e) {
            throw new DAOException("No se pudo calcular el próximo número de presupuesto.", e);
        }
    }

    // Carga las líneas de detalle de un presupuesto, reconstruyendo el ítem del catálogo asociado
    private void cargarDetalles(Connection conexion, Presupuesto presupuesto) throws SQLException {
        String sql = "SELECT d.item_id, d.cantidad, d.precio_unitario, "
                   + "       i.tipo, i.nombre, i.descripcion, i.precio_unitario AS item_precio, i.categoria "
                   + "  FROM detalles_presupuesto d "
                   + "  JOIN items_catalogo i ON i.id = d.item_id "
                   + " WHERE d.presupuesto_id = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, presupuesto.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TipoItem tipo = TipoItem.valueOf(rs.getString("tipo"));
                    ItemCatalogo item;
                    if (tipo == TipoItem.SERVICIO) {
                        item = new Servicio(rs.getInt("item_id"), rs.getString("nombre"),
                                rs.getString("descripcion"), rs.getDouble("item_precio"),
                                rs.getString("categoria"), 0);
                    } else {
                        item = new Repuesto(rs.getInt("item_id"), rs.getString("nombre"),
                                rs.getString("descripcion"), rs.getDouble("item_precio"),
                                rs.getString("categoria"), "N/D", 0);
                    }
                    // Se usa el precio congelado del detalle, no el precio actual del catálogo
                    presupuesto.agregarDetalle(new DetallePresupuesto(
                            item, rs.getInt("cantidad"), rs.getDouble("precio_unitario")));
                }
            }
        }
    }

    // Revierte la transacción ante un error de persistencia
    private void revertir(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.rollback();
            } catch (SQLException e) {
                System.err.println("Advertencia: no se pudo revertir la transacción. " + e.getMessage());
            }
        }
    }

    // Restaura el modo autocommit y cierra la conexión
    private void restaurarYCerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Advertencia: no se pudo restaurar autocommit. " + e.getMessage());
            }
            ConexionBD.cerrar(conexion);
        }
    }
}

package ar.tallerges.modelo.dao;

import ar.tallerges.modelo.ItemCatalogo;
import ar.tallerges.modelo.Repuesto;
import ar.tallerges.modelo.Servicio;
import ar.tallerges.modelo.TipoItem;
import ar.tallerges.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC del contrato ItemCatalogoDAO sobre la tabla unificada `items_catalogo`.
 * Al leer, reconstruye de forma polimórfica un objeto Servicio o Repuesto según el valor del
 * discriminador `tipo` (patrón table-per-hierarchy).
 */
public class ItemCatalogoDAOJdbc implements ItemCatalogoDAO {

    @Override
    public int insertar(ItemCatalogo item) throws DAOException {
        String sql = "INSERT INTO items_catalogo (tipo, nombre, descripcion, precio_unitario, categoria) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, item.getTipo().name());
            ps.setString(2, item.getNombre());
            ps.setString(3, item.getDescripcion());
            ps.setDouble(4, item.getPrecioUnitario());
            ps.setString(5, item.getCategoria());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    item.setId(claves.getInt(1));
                }
            }
            return item.getId();
        } catch (SQLException e) {
            throw new DAOException("No se pudo registrar el ítem '" + item.getNombre() + "' en el catálogo.", e);
        }
    }

    @Override
    public List<ItemCatalogo> listar() throws DAOException {
        String sql = "SELECT id, tipo, nombre, descripcion, precio_unitario, categoria, activo "
                   + "FROM items_catalogo WHERE activo = TRUE ORDER BY tipo, nombre";
        List<ItemCatalogo> items = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                items.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("No se pudo obtener el catálogo de ítems.", e);
        }
        return items;
    }

    @Override
    public ItemCatalogo buscarPorId(int id) throws DAOException {
        String sql = "SELECT id, tipo, nombre, descripcion, precio_unitario, categoria, activo "
                   + "FROM items_catalogo WHERE id = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("No se pudo buscar el ítem con id " + id + ".", e);
        }
    }

    /**
     * Reconstrucción polimórfica: según el discriminador `tipo` instancia un Servicio o un
     * Repuesto. Los atributos específicos de cada subtipo no se persisten en la tabla unificada,
     * por lo que se inicializan con valores por defecto.
     */
    private ItemCatalogo mapear(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nombre = rs.getString("nombre");
        String descripcion = rs.getString("descripcion");
        double precio = rs.getDouble("precio_unitario");
        String categoria = rs.getString("categoria");
        TipoItem tipo = TipoItem.valueOf(rs.getString("tipo"));

        ItemCatalogo item;
        if (tipo == TipoItem.SERVICIO) {
            item = new Servicio(id, nombre, descripcion, precio, categoria, 0);
        } else {
            item = new Repuesto(id, nombre, descripcion, precio, categoria, "N/D", 0);
        }
        item.setActivo(rs.getBoolean("activo"));
        return item;
    }
}

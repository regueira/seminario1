package ar.tallerges.controlador;

import ar.tallerges.modelo.ItemCatalogo;
import ar.tallerges.modelo.Repuesto;
import ar.tallerges.modelo.Servicio;
import ar.tallerges.modelo.TipoItem;
import ar.tallerges.modelo.dao.DAOException;
import ar.tallerges.modelo.dao.ItemCatalogoDAO;
import ar.tallerges.modelo.dao.ItemCatalogoDAOJdbc;

import java.util.List;

/**
 * Controlador del subsistema Catálogo (patrón MVC). Crea de forma polimórfica el subtipo de
 * ítem correcto (Servicio o Repuesto) según lo indicado por la vista y delega la persistencia
 * en ItemCatalogoDAO.
 */
public class GestorCatalogo {

    private final ItemCatalogoDAO itemDAO;

    public GestorCatalogo() {
        this.itemDAO = new ItemCatalogoDAOJdbc();
    }

    public List<ItemCatalogo> listarCatalogo() throws DAOException {
        return itemDAO.listar();
    }

    public ItemCatalogo buscarPorId(int id) throws DAOException {
        return itemDAO.buscarPorId(id);
    }

    /**
     * Da de alta un ítem del catálogo. Según el tipo indicado, instancia la subclase
     * concreta de ItemCatalogo correspondiente (demostración de herencia y polimorfismo).
     */
    public ItemCatalogo agregarItem(TipoItem tipo, String nombre, String descripcion,
                                    double precio, String categoria) throws DAOException {
        ItemCatalogo item;
        if (tipo == TipoItem.SERVICIO) {
            item = new Servicio(0, nombre, descripcion, precio, categoria, 0);
        } else {
            item = new Repuesto(0, nombre, descripcion, precio, categoria, "N/D", 0);
        }
        itemDAO.insertar(item);
        return item;
    }
}

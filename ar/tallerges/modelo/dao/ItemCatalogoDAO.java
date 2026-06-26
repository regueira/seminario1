package ar.tallerges.modelo.dao;

import ar.tallerges.modelo.ItemCatalogo;
import java.util.List;

/**
 * Contrato de persistencia para el catálogo unificado de ítems (patrón DAO).
 * La implementación reconstruye polimórficamente objetos Servicio o Repuesto según el
 * discriminador `tipo` almacenado en la tabla items_catalogo.
 */
public interface ItemCatalogoDAO {

    // Inserta un ítem (servicio o repuesto) y devuelve el id autogenerado
    int insertar(ItemCatalogo item) throws DAOException;

    // Devuelve todos los ítems activos del catálogo
    List<ItemCatalogo> listar() throws DAOException;

    // Busca un ítem por su identificador
    ItemCatalogo buscarPorId(int id) throws DAOException;
}

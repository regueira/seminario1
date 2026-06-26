package ar.tallerges.modelo.dao;

import ar.tallerges.modelo.OrdenTrabajo;
import java.util.List;

/**
 * Contrato de persistencia para la entidad OrdenTrabajo (patrón DAO).
 */
public interface OrdenTrabajoDAO {

    // Inserta una orden de trabajo y devuelve el id autogenerado
    int insertar(OrdenTrabajo orden) throws DAOException;

    // Actualiza el estado de una orden existente
    void actualizarEstado(OrdenTrabajo orden) throws DAOException;

    // Devuelve todas las órdenes con su vehículo y mecánico resueltos (consulta con JOIN)
    List<OrdenTrabajo> listar() throws DAOException;

    // Busca una orden por su número de negocio (ej: "ORD-0001")
    OrdenTrabajo buscarPorNumero(String numero) throws DAOException;

    // Devuelve el próximo número correlativo para una nueva orden
    int siguienteNumero() throws DAOException;

    /**
     * Devuelve un arreglo con la cantidad de órdenes en cada estado.
     * El índice del arreglo corresponde al ordinal del enum EstadoOrden, lo que permite
     * un acceso directo por posición (uso de arreglo complementario a las listas dinámicas).
     */
    int[] contarPorEstado() throws DAOException;
}

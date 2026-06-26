package ar.tallerges.modelo.dao;

import ar.tallerges.modelo.Presupuesto;
import java.util.List;

/**
 * Contrato de persistencia para la entidad Presupuesto y sus detalles (patrón DAO).
 */
public interface PresupuestoDAO {

    // Inserta un presupuesto junto con todas sus líneas de detalle, dentro de una transacción
    int insertar(Presupuesto presupuesto) throws DAOException;

    // Reemplaza el encabezado y las líneas de detalle de un presupuesto existente, dentro de una transacción
    void actualizar(Presupuesto presupuesto) throws DAOException;

    // Cambia únicamente el estado (aprobado/pendiente) de un presupuesto, sin tocar sus detalles
    void actualizarEstado(int presupuestoId, boolean aprobado) throws DAOException;

    // Elimina un presupuesto; sus detalles se borran en cascada por la restricción de la base
    void eliminar(int presupuestoId) throws DAOException;

    // Devuelve los presupuestos de una orden, con sus detalles cargados
    List<Presupuesto> buscarPorOrden(int ordenId) throws DAOException;

    // Devuelve el próximo número correlativo para un nuevo presupuesto
    int siguienteNumero() throws DAOException;
}

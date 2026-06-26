package ar.tallerges.controlador;

import ar.tallerges.modelo.Mecanico;
import ar.tallerges.modelo.OrdenException;
import ar.tallerges.modelo.OrdenTrabajo;
import ar.tallerges.modelo.Vehiculo;
import ar.tallerges.modelo.dao.DAOException;
import ar.tallerges.modelo.dao.MecanicoDAO;
import ar.tallerges.modelo.dao.MecanicoDAOJdbc;
import ar.tallerges.modelo.dao.OrdenTrabajoDAO;
import ar.tallerges.modelo.dao.OrdenTrabajoDAOJdbc;

import java.util.List;

/**
 * Controlador del subsistema Orden (patrón MVC). Coordina la creación de órdenes, el avance de
 * su máquina de estados y la consulta de mecánicos disponibles para su asignación.
 */
public class GestorOrdenTrabajo {

    private final OrdenTrabajoDAO ordenDAO;
    private final MecanicoDAO mecanicoDAO;

    public GestorOrdenTrabajo() {
        this.ordenDAO = new OrdenTrabajoDAOJdbc();
        this.mecanicoDAO = new MecanicoDAOJdbc();
    }

    public List<OrdenTrabajo> listarOrdenes() throws DAOException {
        return ordenDAO.listar();
    }

    public List<Mecanico> listarMecanicos() throws DAOException {
        return mecanicoDAO.listar();
    }

    public OrdenTrabajo buscarPorNumero(String numero) throws DAOException {
        return ordenDAO.buscarPorNumero(numero);
    }

    // Devuelve el resumen de órdenes por estado en un arreglo indexado por el ordinal del enum
    public int[] resumenPorEstado() throws DAOException {
        return ordenDAO.contarPorEstado();
    }

    /**
     * Crea una nueva orden generando su número correlativo (ORD-NNNN) y persistiéndola
     * en estado inicial RECIBIDO.
     */
    public OrdenTrabajo crearOrden(Vehiculo vehiculo, Mecanico mecanico, String descripcionProblema,
                                   String fechaIngreso, String fechaEstimadaEntrega) throws DAOException {
        String numero = String.format("ORD-%04d", ordenDAO.siguienteNumero());
        OrdenTrabajo orden = new OrdenTrabajo(0, numero, vehiculo, mecanico,
                descripcionProblema, fechaIngreso);
        orden.setFechaEstimadaEntrega(fechaEstimadaEntrega);
        ordenDAO.insertar(orden);
        return orden;
    }

    /**
     * Avanza el estado de la orden aplicando la regla de negocio (no se puede avanzar una orden
     * ya entregada) y persiste el nuevo estado en la base.
     */
    public void avanzarEstado(OrdenTrabajo orden) throws DAOException, OrdenException {
        orden.avanzarEstado();              // regla de negocio (puede lanzar OrdenException)
        ordenDAO.actualizarEstado(orden);   // persistencia del nuevo estado
    }
}

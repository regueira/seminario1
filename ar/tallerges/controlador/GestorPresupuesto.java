package ar.tallerges.controlador;

import ar.tallerges.modelo.DetallePresupuesto;
import ar.tallerges.modelo.EstadoOrden;
import ar.tallerges.modelo.OrdenException;
import ar.tallerges.modelo.OrdenTrabajo;
import ar.tallerges.modelo.Presupuesto;
import ar.tallerges.modelo.dao.DAOException;
import ar.tallerges.modelo.dao.OrdenTrabajoDAO;
import ar.tallerges.modelo.dao.OrdenTrabajoDAOJdbc;
import ar.tallerges.modelo.dao.PresupuestoDAO;
import ar.tallerges.modelo.dao.PresupuestoDAOJdbc;

import java.time.LocalDate;
import java.util.List;

/**
 * Controlador del subsistema Presupuesto (patrón MVC). Arma el presupuesto a partir de las
 * líneas seleccionadas en la vista, le asigna número y fecha y delega su persistencia
 * transaccional en PresupuestoDAO.
 */
public class GestorPresupuesto {

    private final PresupuestoDAO presupuestoDAO;
    private final OrdenTrabajoDAO ordenDAO;

    public GestorPresupuesto() {
        this.presupuestoDAO = new PresupuestoDAOJdbc();
        this.ordenDAO = new OrdenTrabajoDAOJdbc();
    }

    public List<Presupuesto> listarPorOrden(int ordenId) throws DAOException {
        return presupuestoDAO.buscarPorOrden(ordenId);
    }

    /**
     * Crea un presupuesto con sus detalles para una orden, generando número correlativo
     * (PRE-NNNN) y fecha del día.
     */
    public Presupuesto crearPresupuesto(OrdenTrabajo orden, List<DetallePresupuesto> detalles,
                                        boolean aprobado) throws DAOException {
        String numero = String.format("PRE-%04d", presupuestoDAO.siguienteNumero());
        Presupuesto presupuesto = new Presupuesto(0, numero, orden.getId(), LocalDate.now().toString());
        for (DetallePresupuesto detalle : detalles) {
            presupuesto.agregarDetalle(detalle);
        }
        presupuesto.setAprobado(aprobado);
        presupuestoDAO.insertar(presupuesto);
        return presupuesto;
    }

    /**
     * Reemplaza las líneas de un presupuesto existente por las nuevas y persiste el cambio.
     * Regla de negocio: un presupuesto aprobado queda bloqueado y no admite modificaciones.
     */
    public void actualizarPresupuesto(Presupuesto presupuesto, List<DetallePresupuesto> nuevosDetalles)
            throws DAOException, OrdenException {
        if (presupuesto.isAprobado()) {
            throw new OrdenException("El presupuesto " + presupuesto.getNumero()
                    + " está aprobado y no puede modificarse.");
        }
        presupuesto.getDetalles().clear();
        for (DetallePresupuesto detalle : nuevosDetalles) {
            presupuesto.agregarDetalle(detalle);
        }
        presupuestoDAO.actualizar(presupuesto);
    }

    /**
     * Aprueba un presupuesto pendiente. Si ya estaba aprobado, se considera un error de negocio.
     * Al aprobarlo, si la orden asociada está en diagnóstico, se la hace avanzar a "en reparación":
     * es la transición «aprobar presupuesto» del ciclo de vida de la orden (Figura 11).
     */
    public void aprobarPresupuesto(Presupuesto presupuesto, OrdenTrabajo orden)
            throws DAOException, OrdenException {
        if (presupuesto.isAprobado()) {
            throw new OrdenException("El presupuesto " + presupuesto.getNumero() + " ya está aprobado.");
        }
        presupuesto.aprobar();
        presupuestoDAO.actualizarEstado(presupuesto.getId(), true);

        // La aprobación habilita la reparación solo si la orden estaba en diagnóstico
        if (orden != null && orden.getEstado() == EstadoOrden.EN_DIAGNOSTICO) {
            orden.avanzarEstado();              // EN_DIAGNOSTICO -> EN_REPARACION
            ordenDAO.actualizarEstado(orden);   // persiste el nuevo estado de la orden
        }
    }

    /**
     * Elimina un presupuesto pendiente. Un presupuesto aprobado queda bloqueado y no puede eliminarse.
     */
    public void eliminarPresupuesto(Presupuesto presupuesto) throws DAOException, OrdenException {
        if (presupuesto.isAprobado()) {
            throw new OrdenException("El presupuesto " + presupuesto.getNumero()
                    + " está aprobado y no puede eliminarse.");
        }
        presupuestoDAO.eliminar(presupuesto.getId());
    }
}

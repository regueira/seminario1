package ar.tallerges.modelo;

/**
 * Estados del ciclo de vida de una orden de trabajo.
 * Las transiciones válidas son lineales: RECIBIDO → EN_DIAGNOSTICO → EN_REPARACION → TERMINADO → ENTREGADO.
 */
public enum EstadoOrden {
    RECIBIDO,
    EN_DIAGNOSTICO,
    EN_REPARACION,
    TERMINADO,
    ENTREGADO
}

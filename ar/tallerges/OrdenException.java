package ar.tallerges;

/**
 * Excepción personalizada para errores de negocio en la gestión de órdenes de trabajo.
 * Se lanza cuando se intenta realizar una operación inválida (ej: avanzar una orden ya entregada,
 * registrar un vehículo con año fuera de rango, crear una orden sin cliente).
 */
public class OrdenException extends Exception {

    public OrdenException(String mensaje) {
        super(mensaje);
    }
}

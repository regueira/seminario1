package ar.tallerges.modelo;

/**
 * Excepción personalizada para errores de negocio del dominio.
 * Se lanza cuando se intenta realizar una operación inválida según las reglas del taller
 * (por ejemplo: avanzar una orden ya entregada, registrar un vehículo con año fuera de rango,
 * o crear una orden sin vehículo). Al ser una excepción verificada (checked), el compilador
 * obliga a tratarla en el punto donde puede ocurrir el error de negocio.
 */
public class OrdenException extends Exception {

    public OrdenException(String mensaje) {
        super(mensaje);
    }
}

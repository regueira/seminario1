package ar.tallerges.modelo.dao;

/**
 * Excepción propia de la capa de persistencia (DAO).
 * Envuelve las SQLException de bajo nivel que arroja JDBC y las traduce a un error de
 * dominio comprensible para las capas superiores (controlador y vista), que no necesitan
 * conocer los detalles técnicos del acceso a datos. Conserva la causa original para
 * facilitar el diagnóstico.
 */
public class DAOException extends Exception {

    public DAOException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public DAOException(String mensaje) {
        super(mensaje);
    }
}

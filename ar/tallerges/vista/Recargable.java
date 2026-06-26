package ar.tallerges.vista;

/**
 * Contrato para los paneles que necesitan refrescar sus datos al volverse visibles.
 * La ventana principal invoca {@link #recargar()} cuando el usuario activa la pestaña del panel,
 * de modo que los datos creados en otras pestañas (clientes, vehículos, órdenes, ítems del
 * catálogo) queden reflejados sin necesidad de reiniciar la aplicación.
 */
public interface Recargable {

    // Vuelve a cargar desde la base los datos que el panel muestra o usa en sus combos
    void recargar();
}

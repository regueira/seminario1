package ar.tallerges.modelo;

/**
 * Línea de un presupuesto: un ítem del catálogo con su cantidad y precio unitario.
 * El precio unitario se congela al crear el detalle para preservar el valor histórico
 * de la cotización, independientemente de cambios futuros en el precio del catálogo.
 */
public class DetallePresupuesto {

    private ItemCatalogo item;
    private int cantidad;
    private double precioUnitario;

    public DetallePresupuesto(ItemCatalogo item, int cantidad) {
        this.item = item;
        this.cantidad = cantidad;
        this.precioUnitario = item.getPrecioUnitario();  // congela el precio actual del catálogo
    }

    // Constructor usado por el DAO al reconstruir el detalle desde la base con su precio histórico
    public DetallePresupuesto(ItemCatalogo item, int cantidad, double precioUnitario) {
        this.item = item;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    // Calcula el importe de la línea: cantidad por precio unitario congelado
    public double calcularSubtotal() {
        return cantidad * precioUnitario;
    }

    public ItemCatalogo getItem() { return item; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }

    @Override
    public String toString() {
        return String.format("%s x%d @ $%.2f = $%.2f",
                item.getNombre(), cantidad, precioUnitario, calcularSubtotal());
    }
}

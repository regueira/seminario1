package ar.tallerges;

/**
 * Representa una línea del presupuesto: un ítem del catálogo con su cantidad y precio.
 * El precio unitario se congela al momento de crear el detalle para preservar
 * el valor histórico de la cotización, independientemente de cambios futuros en el catálogo.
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

    // Calcula el importe de esta línea: cantidad por precio unitario congelado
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

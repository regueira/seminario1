package ar.tallerges;

/**
 * Subclase concreta de ItemCatalogo que representa un repuesto del catálogo.
 * Extiende la abstracción del catálogo e incorpora atributos propios de los repuestos:
 * código de fabricante y stock disponible.
 */
public class Repuesto extends ItemCatalogo {

    private String codigoFabricante;
    private int stockDisponible;

    public Repuesto(int id, String nombre, String descripcion, double precioUnitario,
                    String categoria, String codigoFabricante, int stockDisponible) {
        super(id, nombre, descripcion, precioUnitario, categoria, TipoItem.REPUESTO);
        this.codigoFabricante = codigoFabricante;
        this.stockDisponible = stockDisponible;
    }

    // Implementa el método abstracto con el formato de descripción de un repuesto
    @Override
    public String getDescripcionCompleta() {
        return String.format("REPUESTO: %s | Precio: $%.2f | Código: %s | Stock: %d | Categoría: %s",
                getNombre(), getPrecioUnitario(), codigoFabricante, stockDisponible, getCategoria());
    }

    public String getCodigoFabricante() { return codigoFabricante; }
    public int getStockDisponible() { return stockDisponible; }
    public void setStockDisponible(int stock) { this.stockDisponible = stock; }
}

package ar.tallerges.modelo;

/**
 * Subclase concreta de ItemCatalogo que representa un repuesto del catálogo.
 * Hereda los atributos comunes e incorpora atributos propios de los repuestos
 * (código de fabricante y stock disponible). Igual que en Servicio, estos atributos
 * específicos se mantienen en memoria: la tabla unificada items_catalogo sólo persiste
 * los atributos comunes a ambos tipos de ítem.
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

    // Implementa el método abstracto con el formato propio de un repuesto
    @Override
    public String getDescripcionCompleta() {
        return String.format("REPUESTO: %s | Precio: $%.2f | Categoría: %s",
                getNombre(), getPrecioUnitario(), getCategoria());
    }

    public String getCodigoFabricante() { return codigoFabricante; }
    public void setCodigoFabricante(String codigoFabricante) { this.codigoFabricante = codigoFabricante; }
    public int getStockDisponible() { return stockDisponible; }
    public void setStockDisponible(int stock) { this.stockDisponible = stock; }
}

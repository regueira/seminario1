package ar.tallerges.modelo;

/**
 * Subclase concreta de ItemCatalogo que representa un servicio ofrecido por el taller.
 * Hereda los atributos comunes del catálogo e incorpora duracionEstimadaHoras, propio de los
 * servicios. En el prototipo, este atributo específico se mantiene en memoria: la tabla unificada
 * items_catalogo (patrón table-per-hierarchy) sólo persiste los atributos comunes. El esquema
 * admite migrar a tablas por subtipo el día que los atributos diverjan.
 */
public class Servicio extends ItemCatalogo {

    private int duracionEstimadaHoras;

    public Servicio(int id, String nombre, String descripcion,
                    double precioBase, String categoria, int duracionEstimadaHoras) {
        super(id, nombre, descripcion, precioBase, categoria, TipoItem.SERVICIO);
        this.duracionEstimadaHoras = duracionEstimadaHoras;
    }

    // Implementa el método abstracto con el formato propio de un servicio
    @Override
    public String getDescripcionCompleta() {
        return String.format("SERVICIO: %s | Precio: $%.2f | Categoría: %s",
                getNombre(), getPrecioUnitario(), getCategoria());
    }

    public int getDuracionEstimadaHoras() { return duracionEstimadaHoras; }
    public void setDuracionEstimadaHoras(int horas) { this.duracionEstimadaHoras = horas; }
}

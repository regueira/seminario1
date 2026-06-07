package ar.tallerges;

/**
 * Subclase concreta de ItemCatalogo que representa un servicio ofrecido por el taller.
 * Extiende la abstracción del catálogo e incorpora el atributo duracionEstimadaHoras,
 * propio de los servicios (no aplica a repuestos).
 */
public class Servicio extends ItemCatalogo {

    private int duracionEstimadaHoras;

    public Servicio(int id, String nombre, String descripcion,
                    double precioBase, String categoria, int duracionEstimadaHoras) {
        super(id, nombre, descripcion, precioBase, categoria, TipoItem.SERVICIO);
        this.duracionEstimadaHoras = duracionEstimadaHoras;
    }

    // Implementa el método abstracto con el formato de descripción de un servicio
    @Override
    public String getDescripcionCompleta() {
        return String.format("SERVICIO: %s | Precio: $%.2f | Duración estimada: %d hs | Categoría: %s",
                getNombre(), getPrecioUnitario(), duracionEstimadaHoras, getCategoria());
    }

    public int getDuracionEstimadaHoras() { return duracionEstimadaHoras; }
    public void setDuracionEstimadaHoras(int horas) { this.duracionEstimadaHoras = horas; }
}

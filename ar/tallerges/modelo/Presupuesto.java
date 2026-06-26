package ar.tallerges.modelo;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Presupuesto asociado a una orden de trabajo, compuesto por uno o más detalles
 * (cada detalle es un ítem del catálogo con su cantidad y precio congelado).
 * El total no se almacena como atributo independiente, sino que se recalcula recorriendo
 * los detalles, evitando inconsistencias entre el total y las líneas que lo componen.
 */
public class Presupuesto {

    private int id;
    private String numero;
    private int ordenId;
    private String fecha;
    private List<DetallePresupuesto> detalles;
    private boolean aprobado;

    public Presupuesto(int id, String numero, int ordenId, String fecha) {
        this.id = id;
        this.numero = numero;
        this.ordenId = ordenId;
        this.fecha = fecha;
        this.detalles = new ArrayList<>();
        this.aprobado = false;
    }

    public void agregarDetalle(DetallePresupuesto detalle) {
        detalles.add(detalle);
    }

    // Recorre la lista de detalles con un Iterator explícito del framework de colecciones,
    // acumulando el subtotal de cada línea (estructura repetitiva sobre una colección dinámica)
    public double calcularTotal() {
        double total = 0.0;
        Iterator<DetallePresupuesto> it = detalles.iterator();
        while (it.hasNext()) {
            DetallePresupuesto d = it.next();
            total += d.calcularSubtotal();
        }
        return total;
    }

    public void aprobar() { this.aprobado = true; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public int getOrdenId() { return ordenId; }
    public void setOrdenId(int ordenId) { this.ordenId = ordenId; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public List<DetallePresupuesto> getDetalles() { return detalles; }
    public boolean isAprobado() { return aprobado; }
    public void setAprobado(boolean aprobado) { this.aprobado = aprobado; }

    @Override
    public String toString() {
        return String.format("%s | Total: $%.2f | %s",
                numero, calcularTotal(), aprobado ? "Aprobado" : "Pendiente");
    }
}

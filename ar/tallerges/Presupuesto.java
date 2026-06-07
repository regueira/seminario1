package ar.tallerges;

import java.util.ArrayList;
import java.util.List;

// Presupuesto asociado a una orden de trabajo, compuesto por uno o más detalles (ítems + cantidades)
public class Presupuesto {

    private int id;
    private String numero;
    private List<DetallePresupuesto> detalles;
    private boolean aprobado;

    public Presupuesto(int id, String numero) {
        this.id = id;
        this.numero = numero;
        this.detalles = new ArrayList<>();
        this.aprobado = false;
    }

    public void agregarDetalle(DetallePresupuesto detalle) {
        detalles.add(detalle);
    }

    // Recorre la lista de detalles acumulando el subtotal de cada línea
    public double calcularTotal() {
        double total = 0.0;
        for (DetallePresupuesto d : detalles) {
            total += d.calcularSubtotal();
        }
        return total;
    }

    public void aprobar() { this.aprobado = true; }

    public int getId() { return id; }
    public String getNumero() { return numero; }
    public List<DetallePresupuesto> getDetalles() { return detalles; }
    public boolean isAprobado() { return aprobado; }

    @Override
    public String toString() {
        return String.format("Presupuesto %s | Total: $%.2f | %s",
                numero, calcularTotal(), aprobado ? "Aprobado" : "Pendiente");
    }
}

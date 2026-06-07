package ar.tallerges;

import java.util.ArrayList;
import java.util.List;

/**
 * Registro central de cada intervención del taller sobre un vehículo.
 * Implementa una máquina de estados lineal: las transiciones son RECIBIDO → EN_DIAGNOSTICO
 * → EN_REPARACION → TERMINADO → ENTREGADO. Cualquier intento de avanzar desde ENTREGADO
 * lanza OrdenException.
 */
public class OrdenTrabajo {

    private int id;
    private String numero;
    private Vehiculo vehiculo;
    private Mecanico mecanico;
    private String descripcionProblema;
    private EstadoOrden estado;
    private List<Presupuesto> presupuestos;
    private String fechaIngreso;

    public OrdenTrabajo(int id, String numero, Vehiculo vehiculo, Mecanico mecanico,
                        String descripcionProblema, String fechaIngreso) {
        this.id = id;
        this.numero = numero;
        this.vehiculo = vehiculo;
        this.mecanico = mecanico;
        this.descripcionProblema = descripcionProblema;
        this.estado = EstadoOrden.RECIBIDO;
        this.presupuestos = new ArrayList<>();
        this.fechaIngreso = fechaIngreso;
    }

    /**
     * Avanza al siguiente estado en el ciclo de vida de la orden.
     * Lanza OrdenException si la orden ya fue entregada y no puede avanzar más.
     */
    public void avanzarEstado() throws OrdenException {
        switch (estado) {
            case RECIBIDO:
                estado = EstadoOrden.EN_DIAGNOSTICO;
                break;
            case EN_DIAGNOSTICO:
                estado = EstadoOrden.EN_REPARACION;
                break;
            case EN_REPARACION:
                estado = EstadoOrden.TERMINADO;
                break;
            case TERMINADO:
                estado = EstadoOrden.ENTREGADO;
                break;
            case ENTREGADO:
                throw new OrdenException("La orden " + numero + " ya fue entregada y no puede avanzar más.");
        }
    }

    public void agregarPresupuesto(Presupuesto presupuesto) {
        presupuestos.add(presupuesto);
    }

    public void asignarMecanico(Mecanico mecanico) {
        this.mecanico = mecanico;
    }

    public int getId() { return id; }
    public String getNumero() { return numero; }
    public Vehiculo getVehiculo() { return vehiculo; }
    public Mecanico getMecanico() { return mecanico; }
    public String getDescripcionProblema() { return descripcionProblema; }
    public EstadoOrden getEstado() { return estado; }
    public List<Presupuesto> getPresupuestos() { return presupuestos; }
    public String getFechaIngreso() { return fechaIngreso; }

    @Override
    public String toString() {
        String mecNombre = mecanico != null ? mecanico.getNombre() : "Sin asignar";
        return String.format("[%s] %s %s %d (Patente: %s) | Mecánico: %s | Estado: %s | Ingreso: %s",
                numero, vehiculo.getMarca(), vehiculo.getModelo(), vehiculo.getAnio(),
                vehiculo.getPatente(), mecNombre, estado, fechaIngreso);
    }
}

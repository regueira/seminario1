package ar.tallerges.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Registro central de cada intervención del taller sobre un vehículo.
 * Implementa una máquina de estados lineal: RECIBIDO → EN_DIAGNOSTICO → EN_REPARACION →
 * TERMINADO → ENTREGADO. Cualquier intento de avanzar desde ENTREGADO lanza OrdenException.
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
    private String fechaEstimadaEntrega;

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
     * Avanza al siguiente estado del ciclo de vida de la orden.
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
                throw new OrdenException("La orden " + numero
                        + " ya fue entregada y no puede avanzar más.");
        }
    }

    public void agregarPresupuesto(Presupuesto presupuesto) {
        presupuestos.add(presupuesto);
    }

    public void asignarMecanico(Mecanico mecanico) {
        this.mecanico = mecanico;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Vehiculo getVehiculo() { return vehiculo; }
    public void setVehiculo(Vehiculo vehiculo) { this.vehiculo = vehiculo; }
    public Mecanico getMecanico() { return mecanico; }
    public String getDescripcionProblema() { return descripcionProblema; }
    public void setDescripcionProblema(String descripcionProblema) { this.descripcionProblema = descripcionProblema; }
    public EstadoOrden getEstado() { return estado; }
    public void setEstado(EstadoOrden estado) { this.estado = estado; }
    public List<Presupuesto> getPresupuestos() { return presupuestos; }
    public String getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(String fechaIngreso) { this.fechaIngreso = fechaIngreso; }
    public String getFechaEstimadaEntrega() { return fechaEstimadaEntrega; }
    public void setFechaEstimadaEntrega(String fechaEstimadaEntrega) { this.fechaEstimadaEntrega = fechaEstimadaEntrega; }

    @Override
    public String toString() {
        String mecNombre = mecanico != null ? mecanico.getNombre() : "Sin asignar";
        String veh = vehiculo != null
                ? vehiculo.getMarca() + " " + vehiculo.getModelo() + " (" + vehiculo.getPatente() + ")"
                : "Sin vehículo";
        return String.format("[%s] %s | Mecánico: %s | Estado: %s | Ingreso: %s",
                numero, veh, mecNombre, estado, fechaIngreso);
    }
}

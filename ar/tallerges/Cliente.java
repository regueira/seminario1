package ar.tallerges;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa un cliente del taller. Aplica encapsulamiento:
 * todos los atributos son privados y se acceden mediante getters y setters públicos.
 */
public class Cliente {

    private int id;
    private String nombre;
    private String dni;
    private String telefono;
    private String email;
    private String direccion;
    private boolean activo;
    private List<Vehiculo> vehiculos;

    public Cliente(int id, String nombre, String dni,
                   String telefono, String email, String direccion) {
        this.id = id;
        this.nombre = nombre;
        this.dni = dni;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
        this.activo = true;
        this.vehiculos = new ArrayList<>();
    }

    // Asocia un vehículo registrado a este cliente
    public void agregarVehiculo(Vehiculo vehiculo) {
        vehiculos.add(vehiculo);
    }

    public List<Vehiculo> getVehiculos() { return vehiculos; }
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDni() { return dni; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return String.format("[%d] %s | DNI: %s | Tel: %s | Vehículos: %d",
                id, nombre, dni, telefono, vehiculos.size());
    }
}

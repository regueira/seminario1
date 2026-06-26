package ar.tallerges.modelo;

import java.time.Year;

/**
 * Entidad del dominio que representa un vehículo asociado a un cliente.
 * Incluye una validación estática del año para garantizar la coherencia de los datos
 * antes de persistirlos en la base.
 */
public class Vehiculo {

    private int id;
    private int clienteId;
    private String marca;
    private String modelo;
    private int anio;
    private String patente;
    private int kilometraje;

    public Vehiculo(int id, int clienteId, String marca, String modelo,
                    int anio, String patente, int kilometraje) {
        this.id = id;
        this.clienteId = clienteId;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.patente = patente;
        this.kilometraje = kilometraje;
    }

    /**
     * Valida que el año esté en un rango razonable: desde 1950 hasta el año actual + 1
     * (para admitir modelos del año siguiente comercializados de forma anticipada).
     */
    public static boolean validarAnio(int anio) {
        int maximo = Year.now().getValue() + 1;
        return anio >= 1950 && anio <= maximo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getClienteId() { return clienteId; }
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public int getAnio() { return anio; }
    public void setAnio(int anio) { this.anio = anio; }
    public String getPatente() { return patente; }
    public void setPatente(String patente) { this.patente = patente; }
    public int getKilometraje() { return kilometraje; }
    public void setKilometraje(int kilometraje) { this.kilometraje = kilometraje; }

    @Override
    public String toString() {
        return String.format("[%d] %s %s %d | Patente: %s | KM: %d",
                id, marca, modelo, anio, patente, kilometraje);
    }
}

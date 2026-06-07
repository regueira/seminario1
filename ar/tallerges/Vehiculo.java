package ar.tallerges;

/**
 * Representa un vehículo asociado a un cliente del taller.
 * Incluye validación estática del año para garantizar coherencia de los datos registrados.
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

    // Valida que el año esté en el rango razonable para un vehículo en circulación
    public static boolean validarAnio(int anio) {
        return anio >= 1950 && anio <= 2027;
    }

    public int getId() { return id; }
    public int getClienteId() { return clienteId; }
    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public int getAnio() { return anio; }
    public String getPatente() { return patente; }
    public int getKilometraje() { return kilometraje; }
    public void setKilometraje(int kilometraje) { this.kilometraje = kilometraje; }

    @Override
    public String toString() {
        return String.format("[%d] %s %s %d | Patente: %s | KM: %d",
                id, marca, modelo, anio, patente, kilometraje);
    }
}

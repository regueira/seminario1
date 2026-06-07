package ar.tallerges;

// Representa un mecánico del taller, con su especialidad y disponibilidad actual
public class Mecanico {

    private int id;
    private String nombre;
    private String especialidad;
    private boolean disponible;

    public Mecanico(int id, String nombre, String especialidad) {
        this.id = id;
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.disponible = true;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEspecialidad() { return especialidad; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    @Override
    public String toString() {
        return String.format("[%d] %s | Especialidad: %s | %s",
                id, nombre, especialidad, disponible ? "Disponible" : "Ocupado");
    }
}

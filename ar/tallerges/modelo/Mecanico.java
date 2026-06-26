package ar.tallerges.modelo;

// Entidad del dominio: mecánico del taller, con su especialidad y disponibilidad actual
public class Mecanico {

    private int id;
    private String nombre;
    private String especialidad;
    private boolean disponible;

    public Mecanico(int id, String nombre, String especialidad) {
        this(id, nombre, especialidad, true);
    }

    // Constructor completo usado por el DAO al reconstruir el objeto desde la base
    public Mecanico(int id, String nombre, String especialidad, boolean disponible) {
        this.id = id;
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.disponible = disponible;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    @Override
    public String toString() {
        return String.format("[%d] %s | %s | %s",
                id, nombre, especialidad, disponible ? "Disponible" : "Ocupado");
    }
}

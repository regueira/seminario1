package ar.tallerges.modelo;

/**
 * Clase abstracta que representa un ítem del catálogo del taller.
 * Abstrae los atributos comunes a servicios y repuestos (nombre, precio, categoría) y define
 * el método abstracto getDescripcionCompleta(), que cada subclase concreta (Servicio, Repuesto)
 * resuelve con la información específica de su tipo. No puede instanciarse directamente.
 */
public abstract class ItemCatalogo {

    private int id;
    private String nombre;
    private String descripcion;
    private double precioUnitario;
    private String categoria;
    private boolean activo;
    private TipoItem tipo;

    public ItemCatalogo(int id, String nombre, String descripcion,
                        double precioUnitario, String categoria, TipoItem tipo) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioUnitario = precioUnitario;
        this.categoria = categoria;
        this.tipo = tipo;
        this.activo = true;
    }

    // Cada subclase describe el ítem con sus atributos específicos (polimorfismo)
    public abstract String getDescripcionCompleta();

    // Calcula el precio final con IVA del 21% aplicado sobre el precio base
    public double calcularPrecioConIva() {
        return precioUnitario * 1.21;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public TipoItem getTipo() { return tipo; }

    @Override
    public String toString() {
        return String.format("[%d] %s — $%.2f (%s)", id, nombre, precioUnitario, tipo);
    }
}

package ar.tallerges;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase principal de negocio del sistema. Centraliza las listas de entidades del dominio
 * (clientes, mecánicos, órdenes, catálogo) y expone los métodos de gestión que utiliza el menú.
 * La lista catalogo es de tipo List<ItemCatalogo>, lo que permite almacenar polimórficamente
 * tanto objetos Servicio como Repuesto.
 */
public class Taller {

    private String nombre;
    private List<Cliente> clientes;
    private List<Mecanico> mecanicos;
    private List<OrdenTrabajo> ordenes;
    private List<ItemCatalogo> catalogo;

    private int contadorClientes;
    private int contadorVehiculos;
    private int contadorOrdenes;
    private int contadorPresupuestos;

    public Taller(String nombre) {
        this.nombre = nombre;
        this.clientes = new ArrayList<>();
        this.mecanicos = new ArrayList<>();
        this.ordenes = new ArrayList<>();
        this.catalogo = new ArrayList<>();
        this.contadorClientes = 1;
        this.contadorVehiculos = 1;
        this.contadorOrdenes = 1;
        this.contadorPresupuestos = 1;
    }

    // Crea y registra un nuevo cliente en el sistema
    public Cliente registrarCliente(String nombre, String dni, String telefono,
                                    String email, String direccion) {
        Cliente cliente = new Cliente(contadorClientes++, nombre, dni, telefono, email, direccion);
        clientes.add(cliente);
        return cliente;
    }

    // Registra un mecánico con su especialidad; lo agrega a la lista del taller
    public Mecanico registrarMecanico(String nombre, String especialidad) {
        Mecanico mecanico = new Mecanico(mecanicos.size() + 1, nombre, especialidad);
        mecanicos.add(mecanico);
        return mecanico;
    }

    /**
     * Registra un vehículo y lo asocia al cliente indicado.
     * Valida el año antes de crear el objeto; lanza OrdenException si el año es inválido
     * o si el cliente no existe.
     */
    public Vehiculo registrarVehiculo(int clienteId, String marca, String modelo,
                                      int anio, String patente, int km) throws OrdenException {
        if (!Vehiculo.validarAnio(anio)) {
            throw new OrdenException("Año de vehículo inválido: " + anio
                    + ". Rango permitido: 1950 a 2027.");
        }
        Cliente cliente = buscarClientePorId(clienteId);
        if (cliente == null) {
            throw new OrdenException("No se encontró el cliente con ID " + clienteId);
        }
        Vehiculo vehiculo = new Vehiculo(contadorVehiculos++, clienteId, marca, modelo,
                anio, patente, km);
        cliente.agregarVehiculo(vehiculo);
        return vehiculo;
    }

    // Crea una nueva orden de trabajo y la registra en el sistema
    public OrdenTrabajo crearOrden(Vehiculo vehiculo, Mecanico mecanico,
                                   String descripcionProblema, String fecha) throws OrdenException {
        if (vehiculo == null) {
            throw new OrdenException("El vehículo no puede ser nulo.");
        }
        String numero = String.format("ORD-%04d", contadorOrdenes);
        OrdenTrabajo orden = new OrdenTrabajo(contadorOrdenes++, numero, vehiculo,
                mecanico, descripcionProblema, fecha);
        ordenes.add(orden);
        return orden;
    }

    // Crea un presupuesto con un único ítem y lo asocia a la orden indicada
    public Presupuesto crearPresupuesto(OrdenTrabajo orden, ItemCatalogo item, int cantidad) {
        String numero = String.format("PRES-%04d", contadorPresupuestos);
        Presupuesto presupuesto = new Presupuesto(contadorPresupuestos++, numero);
        presupuesto.agregarDetalle(new DetallePresupuesto(item, cantidad));
        orden.agregarPresupuesto(presupuesto);
        return presupuesto;
    }

    // Agrega un ítem al catálogo (acepta Servicio o Repuesto mediante polimorfismo)
    public void agregarItemCatalogo(ItemCatalogo item) {
        catalogo.add(item);
    }

    // Búsqueda lineal de cliente por ID
    public Cliente buscarClientePorId(int id) {
        for (Cliente c : clientes) {
            if (c.getId() == id) return c;
        }
        return null;
    }

    // Búsqueda lineal de mecánico por ID
    public Mecanico buscarMecanicoPorId(int id) {
        for (Mecanico m : mecanicos) {
            if (m.getId() == id) return m;
        }
        return null;
    }

    // Búsqueda lineal de orden por número (ej: "ORD-0001")
    public OrdenTrabajo buscarOrdenPorNumero(String numero) {
        for (OrdenTrabajo o : ordenes) {
            if (o.getNumero().equals(numero)) return o;
        }
        return null;
    }

    // Búsqueda lineal de ítem del catálogo por ID
    public ItemCatalogo buscarItemPorId(int id) {
        for (ItemCatalogo item : catalogo) {
            if (item.getId() == id) return item;
        }
        return null;
    }

    // Imprime todas las órdenes con su estado actual
    public void listarOrdenes() {
        if (ordenes.isEmpty()) {
            System.out.println("No hay órdenes registradas.");
            return;
        }
        System.out.println("\n--- Órdenes de trabajo ---");
        for (OrdenTrabajo o : ordenes) {
            System.out.println(o);
        }
    }

    // Imprime todos los clientes activos del sistema
    public void listarClientes() {
        if (clientes.isEmpty()) {
            System.out.println("No hay clientes registrados.");
            return;
        }
        System.out.println("\n--- Clientes ---");
        for (Cliente c : clientes) {
            System.out.println(c);
        }
    }

    /**
     * Lista el catálogo usando polimorfismo: invoca getDescripcionCompleta() sobre cada ítem.
     * Dependiendo del tipo en tiempo de ejecución (Servicio o Repuesto), el método
     * ejecutado es el de la subclase correspondiente.
     */
    public void listarCatalogo() {
        if (catalogo.isEmpty()) {
            System.out.println("El catálogo está vacío.");
            return;
        }
        System.out.println("\n--- Catálogo de servicios y repuestos ---");
        for (ItemCatalogo item : catalogo) {
            System.out.println(item.getDescripcionCompleta());
        }
    }

    // Imprime todos los mecánicos con su disponibilidad actual
    public void listarMecanicos() {
        if (mecanicos.isEmpty()) {
            System.out.println("No hay mecánicos registrados.");
            return;
        }
        System.out.println("\n--- Mecánicos ---");
        for (Mecanico m : mecanicos) {
            System.out.println(m);
        }
    }

    public String getNombre() { return nombre; }
    public List<Cliente> getClientes() { return clientes; }
    public List<Mecanico> getMecanicos() { return mecanicos; }
    public List<OrdenTrabajo> getOrdenes() { return ordenes; }
    public List<ItemCatalogo> getCatalogo() { return catalogo; }
}

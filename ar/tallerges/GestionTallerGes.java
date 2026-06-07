package ar.tallerges;

import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Clase principal del sistema TallerGes. Contiene el método main y el menú de consola.
 * El menú usa un bucle do-while con switch para navegar entre opciones, y un bloque
 * try-catch que atrapa InputMismatchException si el usuario ingresa texto donde se espera número.
 */
public class GestionTallerGes {

    private static Taller taller;
    private static Scanner scanner;

    public static void main(String[] args) {
        taller = new Taller("TallerGes - Taller Mecánico");
        scanner = new Scanner(System.in);

        cargarDatosDemostracion();

        int opcion;

        do {
            mostrarMenu();
            try {
                opcion = scanner.nextInt();
                scanner.nextLine(); // limpiar buffer
                procesarOpcion(opcion);
            } catch (InputMismatchException e) {
                // La excepción se produce si el usuario escribe letras donde se espera un entero
                System.out.println("Entrada inválida. Ingresá un número del menú.");
                scanner.nextLine(); // limpiar el buffer después del error
                opcion = -1; // valor centinela para no salir del bucle
            }
        } while (true); // la salida real ocurre con System.exit(0) en la opción 0
    }

    // Muestra las opciones disponibles del sistema
    private static void mostrarMenu() {
        System.out.println("\n=========================================");
        System.out.println("   " + taller.getNombre());
        System.out.println("=========================================");
        System.out.println(" 1. Registrar cliente");
        System.out.println(" 2. Registrar vehículo");
        System.out.println(" 3. Crear orden de trabajo");
        System.out.println(" 4. Avanzar estado de orden");
        System.out.println(" 5. Agregar ítem al catálogo");
        System.out.println(" 6. Crear presupuesto para orden");
        System.out.println(" 7. Listar órdenes de trabajo");
        System.out.println(" 8. Listar clientes");
        System.out.println(" 9. Listar catálogo de servicios/repuestos");
        System.out.println("10. Listar mecánicos");
        System.out.println(" 0. Salir");
        System.out.println("-----------------------------------------");
        System.out.print("Seleccioná una opción: ");
    }

    // Redirige la ejecución según la opción elegida
    private static void procesarOpcion(int opcion) {
        switch (opcion) {
            case 1:
                registrarCliente();
                break;
            case 2:
                registrarVehiculo();
                break;
            case 3:
                crearOrden();
                break;
            case 4:
                avanzarEstadoOrden();
                break;
            case 5:
                agregarItemCatalogo();
                break;
            case 6:
                crearPresupuesto();
                break;
            case 7:
                taller.listarOrdenes();
                break;
            case 8:
                taller.listarClientes();
                break;
            case 9:
                taller.listarCatalogo();
                break;
            case 10:
                taller.listarMecanicos();
                break;
            case 0:
                System.out.println("Cerrando el sistema. ¡Hasta pronto!");
                scanner.close();
                System.exit(0);
                break;
            default:
                System.out.println("Opción no válida. Ingresá un número entre 0 y 10.");
        }
    }

    // Alta de cliente: solicita datos básicos y delega la creación al taller
    private static void registrarCliente() {
        System.out.println("\n--- Registrar cliente ---");
        System.out.print("Nombre completo: ");
        String nombre = scanner.nextLine();
        System.out.print("DNI: ");
        String dni = scanner.nextLine();
        System.out.print("Teléfono: ");
        String telefono = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Dirección: ");
        String direccion = scanner.nextLine();

        Cliente cliente = taller.registrarCliente(nombre, dni, telefono, email, direccion);
        System.out.println("Cliente registrado con ID " + cliente.getId() + ": " + cliente.getNombre());
    }

    // Alta de vehículo: valida el año mediante OrdenException antes de continuar
    private static void registrarVehiculo() {
        System.out.println("\n--- Registrar vehículo ---");
        taller.listarClientes();
        System.out.print("ID del cliente propietario: ");

        try {
            int clienteId = scanner.nextInt();
            scanner.nextLine();

            System.out.print("Marca: ");
            String marca = scanner.nextLine();
            System.out.print("Modelo: ");
            String modelo = scanner.nextLine();
            System.out.print("Año: ");
            int anio = scanner.nextInt();
            scanner.nextLine();
            System.out.print("Patente (ej: ABC123): ");
            String patente = scanner.nextLine();
            System.out.print("Kilometraje: ");
            int km = scanner.nextInt();
            scanner.nextLine();

            Vehiculo vehiculo = taller.registrarVehiculo(clienteId, marca, modelo, anio, patente, km);
            System.out.println("Vehículo registrado: " + vehiculo.getMarca() + " " + vehiculo.getModelo()
                    + " (" + vehiculo.getAnio() + ") - Patente: " + vehiculo.getPatente());

        } catch (InputMismatchException e) {
            System.out.println("Datos inválidos. Verificá que ID, año y km sean números.");
            scanner.nextLine();
        } catch (OrdenException e) {
            System.out.println("Error al registrar vehículo: " + e.getMessage());
        }
    }

    // Creación de orden de trabajo: asocia vehículo y mecánico al ingreso
    private static void crearOrden() {
        System.out.println("\n--- Crear orden de trabajo ---");
        taller.listarClientes();
        System.out.print("ID del cliente: ");

        try {
            int clienteId = scanner.nextInt();
            scanner.nextLine();

            Cliente cliente = taller.buscarClientePorId(clienteId);
            if (cliente == null) {
                System.out.println("Cliente no encontrado.");
                return;
            }
            if (cliente.getVehiculos().isEmpty()) {
                System.out.println("El cliente no tiene vehículos registrados.");
                return;
            }

            // Mostrar vehículos del cliente
            System.out.println("Vehículos del cliente:");
            for (int i = 0; i < cliente.getVehiculos().size(); i++) {
                Vehiculo v = cliente.getVehiculos().get(i);
                System.out.println((i + 1) + ". " + v.getMarca() + " " + v.getModelo()
                        + " - Patente: " + v.getPatente());
            }
            System.out.print("Número de vehículo: ");
            int numVehiculo = scanner.nextInt() - 1;
            scanner.nextLine();

            if (numVehiculo < 0 || numVehiculo >= cliente.getVehiculos().size()) {
                System.out.println("Selección inválida.");
                return;
            }
            Vehiculo vehiculo = cliente.getVehiculos().get(numVehiculo);

            taller.listarMecanicos();
            System.out.print("ID del mecánico asignado (0 para sin asignar): ");
            int mecanicoId = scanner.nextInt();
            scanner.nextLine();
            Mecanico mecanico = mecanicoId > 0 ? taller.buscarMecanicoPorId(mecanicoId) : null;

            System.out.print("Descripción del problema: ");
            String descripcion = scanner.nextLine();
            System.out.print("Fecha de ingreso (ej: 2026-06-01): ");
            String fecha = scanner.nextLine();

            OrdenTrabajo orden = taller.crearOrden(vehiculo, mecanico, descripcion, fecha);
            System.out.println("Orden creada: " + orden.getNumero() + " | Estado: " + orden.getEstado());

        } catch (InputMismatchException e) {
            System.out.println("Entrada inválida.");
            scanner.nextLine();
        } catch (OrdenException e) {
            System.out.println("Error al crear la orden: " + e.getMessage());
        }
    }

    // Avanza la máquina de estados de una orden; captura OrdenException si ya fue entregada
    private static void avanzarEstadoOrden() {
        System.out.println("\n--- Avanzar estado de orden ---");
        taller.listarOrdenes();
        System.out.print("Número de orden (ej: ORD-0001): ");
        String numero = scanner.nextLine();

        OrdenTrabajo orden = taller.buscarOrdenPorNumero(numero);
        if (orden == null) {
            System.out.println("Orden no encontrada: " + numero);
            return;
        }

        EstadoOrden estadoAnterior = orden.getEstado();
        try {
            orden.avanzarEstado();
            System.out.println("Estado actualizado: " + estadoAnterior + " → " + orden.getEstado());
        } catch (OrdenException e) {
            System.out.println("No se puede avanzar: " + e.getMessage());
        }
    }

    // Da de alta un ítem en el catálogo; permite elegir entre Servicio y Repuesto
    private static void agregarItemCatalogo() {
        System.out.println("\n--- Agregar ítem al catálogo ---");
        System.out.println("Tipo de ítem:");
        System.out.println("1. Servicio");
        System.out.println("2. Repuesto");
        System.out.print("Opción: ");

        try {
            int tipo = scanner.nextInt();
            scanner.nextLine();

            System.out.print("Nombre: ");
            String nombre = scanner.nextLine();
            System.out.print("Descripción: ");
            String descripcion = scanner.nextLine();
            System.out.print("Precio unitario: ");
            double precio = scanner.nextDouble();
            scanner.nextLine();
            System.out.print("Categoría: ");
            String categoria = scanner.nextLine();

            int id = taller.getCatalogo().size() + 1;
            ItemCatalogo item;

            if (tipo == 1) {
                // Creación de un objeto Servicio (subclase de ItemCatalogo)
                System.out.print("Duración estimada (horas): ");
                int horas = scanner.nextInt();
                scanner.nextLine();
                item = new Servicio(id, nombre, descripcion, precio, categoria, horas);
            } else if (tipo == 2) {
                // Creación de un objeto Repuesto (subclase de ItemCatalogo)
                System.out.print("Código de fabricante: ");
                String codigo = scanner.nextLine();
                System.out.print("Stock disponible: ");
                int stock = scanner.nextInt();
                scanner.nextLine();
                item = new Repuesto(id, nombre, descripcion, precio, categoria, codigo, stock);
            } else {
                System.out.println("Tipo inválido.");
                return;
            }

            taller.agregarItemCatalogo(item);
            System.out.println("Ítem agregado al catálogo con ID " + item.getId());

        } catch (InputMismatchException e) {
            System.out.println("Datos inválidos. Verificá precio y stock.");
            scanner.nextLine();
        }
    }

    // Crea un presupuesto de un ítem para una orden existente
    private static void crearPresupuesto() {
        System.out.println("\n--- Crear presupuesto ---");
        taller.listarOrdenes();
        System.out.print("Número de orden: ");
        String numeroOrden = scanner.nextLine();
        OrdenTrabajo orden = taller.buscarOrdenPorNumero(numeroOrden);
        if (orden == null) {
            System.out.println("Orden no encontrada.");
            return;
        }

        taller.listarCatalogo();
        System.out.print("ID del ítem del catálogo: ");

        try {
            int itemId = scanner.nextInt();
            scanner.nextLine();
            System.out.print("Cantidad: ");
            int cantidad = scanner.nextInt();
            scanner.nextLine();

            ItemCatalogo item = taller.buscarItemPorId(itemId);
            if (item == null) {
                System.out.println("Ítem no encontrado.");
                return;
            }

            Presupuesto presupuesto = taller.crearPresupuesto(orden, item, cantidad);
            System.out.println("Presupuesto creado: " + presupuesto.getNumero()
                    + " | Total: $" + String.format("%.2f", presupuesto.calcularTotal()));

        } catch (InputMismatchException e) {
            System.out.println("Datos inválidos.");
            scanner.nextLine();
        }
    }

    /**
     * Pre-carga datos de demostración para facilitar la evaluación del prototipo.
     * Incluye 2 mecánicos, 3 ítems de catálogo (2 servicios + 1 repuesto),
     * 2 clientes con vehículos y 2 órdenes de trabajo en distintos estados.
     */
    private static void cargarDatosDemostracion() {
        // Mecánicos
        Mecanico m1 = taller.registrarMecanico("Carlos Rodríguez", "Motor y transmisión");
        Mecanico m2 = taller.registrarMecanico("Ana Gómez", "Frenos y suspensión");

        // Catálogo (polimorfismo: List<ItemCatalogo> contiene Servicio y Repuesto)
        taller.agregarItemCatalogo(new Servicio(1, "Service mayor", "Cambio de aceite, filtros y bujías",
                8500.0, "Mantenimiento", 3));
        taller.agregarItemCatalogo(new Servicio(2, "Diagnóstico electrónico",
                "Lectura de códigos de falla con scanner", 3200.0, "Diagnóstico", 1));
        taller.agregarItemCatalogo(new Repuesto(3, "Pastillas de freno delantera",
                "Juego completo original", 4200.0, "Frenos", "BOSCH-F002B", 12));

        // Clientes con vehículos
        Cliente c1 = taller.registrarCliente("Juan Martínez", "28345678",
                "11-4567-8901", "jmartinez@email.com", "Av. Corrientes 1234, CABA");
        Cliente c2 = taller.registrarCliente("María López", "35901234",
                "11-2345-6789", "mlopez@email.com", "Calle Falsa 123, GBA");

        try {
            Vehiculo v1 = taller.registrarVehiculo(c1.getId(), "Toyota", "Corolla",
                    2019, "AB123CD", 65000);
            Vehiculo v2 = taller.registrarVehiculo(c2.getId(), "Volkswagen", "Gol",
                    2015, "XY456EF", 98000);

            // Órdenes de trabajo en distintos estados
            OrdenTrabajo o1 = taller.crearOrden(v1, m1,
                    "Ruido en el motor al acelerar", "2026-05-28");
            OrdenTrabajo o2 = taller.crearOrden(v2, m2,
                    "Frenos chirrían y pedal esponjoso", "2026-05-30");

            // Avanzar estados para mostrar la máquina de estados
            o1.avanzarEstado(); // RECIBIDO → EN_DIAGNOSTICO
            o1.avanzarEstado(); // EN_DIAGNOSTICO → EN_REPARACION

            // Agregar presupuesto a la primera orden
            taller.crearPresupuesto(o1, taller.buscarItemPorId(1), 1);
            taller.crearPresupuesto(o2, taller.buscarItemPorId(3), 2);

        } catch (OrdenException e) {
            System.out.println("Error cargando datos de demostración: " + e.getMessage());
        }

        System.out.println("Sistema iniciado con datos de demostración cargados.");
    }
}

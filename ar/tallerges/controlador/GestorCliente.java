package ar.tallerges.controlador;

import ar.tallerges.modelo.Cliente;
import ar.tallerges.modelo.OrdenException;
import ar.tallerges.modelo.Vehiculo;
import ar.tallerges.modelo.dao.ClienteDAO;
import ar.tallerges.modelo.dao.ClienteDAOJdbc;
import ar.tallerges.modelo.dao.DAOException;
import ar.tallerges.modelo.dao.VehiculoDAO;
import ar.tallerges.modelo.dao.VehiculoDAOJdbc;

import java.util.List;

/**
 * Controlador del subsistema Cliente (patrón MVC). Recibe las solicitudes de la vista,
 * aplica las reglas de negocio (por ejemplo, la validación del año del vehículo) y delega
 * la persistencia en los DAO. Programa contra las interfaces ClienteDAO y VehiculoDAO, no
 * contra sus implementaciones concretas.
 */
public class GestorCliente {

    private final ClienteDAO clienteDAO;
    private final VehiculoDAO vehiculoDAO;

    public GestorCliente() {
        this.clienteDAO = new ClienteDAOJdbc();
        this.vehiculoDAO = new VehiculoDAOJdbc();
    }

    public List<Cliente> listarClientes() throws DAOException {
        return clienteDAO.listar();
    }

    public Cliente registrarCliente(String nombre, String dni, String telefono,
                                    String email, String direccion) throws DAOException {
        Cliente cliente = new Cliente(0, nombre, dni, telefono, email, direccion);
        clienteDAO.insertar(cliente);
        return cliente;
    }

    public void actualizarCliente(Cliente cliente) throws DAOException {
        clienteDAO.actualizar(cliente);
    }

    public List<Vehiculo> listarVehiculos(int clienteId) throws DAOException {
        return vehiculoDAO.listarPorCliente(clienteId);
    }

    /**
     * Registra un vehículo aplicando la regla de negocio de validación del año antes de persistir.
     * Lanza OrdenException si el año está fuera del rango admitido por el dominio.
     */
    public Vehiculo registrarVehiculo(int clienteId, String marca, String modelo,
                                      int anio, String patente, int kilometraje)
            throws DAOException, OrdenException {
        if (!Vehiculo.validarAnio(anio)) {
            throw new OrdenException("El año " + anio + " está fuera del rango permitido (1950 en adelante).");
        }
        Vehiculo vehiculo = new Vehiculo(0, clienteId, marca, modelo, anio, patente, kilometraje);
        vehiculoDAO.insertar(vehiculo);
        return vehiculo;
    }
}

package ar.tallerges.modelo.dao;

import ar.tallerges.modelo.Vehiculo;
import java.util.List;

/**
 * Contrato de persistencia para la entidad Vehiculo (patrón DAO).
 */
public interface VehiculoDAO {

    // Inserta un vehículo asociado a un cliente y devuelve el id autogenerado
    int insertar(Vehiculo vehiculo) throws DAOException;

    // Devuelve los vehículos de un cliente
    List<Vehiculo> listarPorCliente(int clienteId) throws DAOException;

    // Busca un vehículo por su identificador
    Vehiculo buscarPorId(int id) throws DAOException;
}

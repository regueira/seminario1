package ar.tallerges.modelo.dao;

import ar.tallerges.modelo.Cliente;
import java.util.List;

/**
 * Contrato de persistencia para la entidad Cliente (patrón DAO).
 * Define las operaciones de acceso a datos sin comprometer una tecnología concreta;
 * la implementación JDBC vive en ClienteDAOJdbc. Esta interfaz desacopla el controlador
 * del mecanismo de almacenamiento: el día que cambie el motor, sólo cambia la implementación.
 */
public interface ClienteDAO {

    // Inserta un cliente y devuelve el id autogenerado por la base
    int insertar(Cliente cliente) throws DAOException;

    // Actualiza los datos de un cliente existente
    void actualizar(Cliente cliente) throws DAOException;

    // Devuelve todos los clientes activos
    List<Cliente> listar() throws DAOException;

    // Busca un cliente por su identificador
    Cliente buscarPorId(int id) throws DAOException;

    // Busca un cliente por su DNI (clave de negocio única)
    Cliente buscarPorDni(String dni) throws DAOException;
}

package ar.tallerges.modelo.dao;

import ar.tallerges.modelo.Mecanico;
import java.util.List;

/**
 * Contrato de persistencia para la entidad Mecanico (patrón DAO).
 */
public interface MecanicoDAO {

    // Devuelve todos los mecánicos del taller
    List<Mecanico> listar() throws DAOException;

    // Busca un mecánico por su identificador
    Mecanico buscarPorId(int id) throws DAOException;
}

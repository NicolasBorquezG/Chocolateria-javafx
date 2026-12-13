package cl.elprofecarreno.app.dao;

import cl.elprofecarreno.app.dao.entity.Cliente;
import cl.elprofecarreno.app.dao.excepcion.DAOException;
import java.util.List;
import java.util.Optional;

public interface ClienteDAO {
    List<Cliente> findAll() throws DAOException;
    Optional<Cliente> findByRut(String rut) throws DAOException;
    /** Inserta si no existe; en cualquier caso devuelve un Cliente con id asignado. */
    Cliente saveOrGet(Cliente cliente) throws DAOException;
}
package cl.elprofecarreno.app.dao;

import cl.elprofecarreno.app.dao.entity.Lote;
import cl.elprofecarreno.app.dao.excepcion.DAOException;
import java.util.List;
import java.util.Optional;

public interface LoteDAO {
    List<Lote> findAll() throws DAOException;
    Optional<Lote> findById(int id) throws DAOException;
    Optional<Lote> findByCodigo(String codigo) throws DAOException;
    void save(Lote lote) throws DAOException;
    void update(Lote lote) throws DAOException;
    void delete(int id) throws DAOException;
    int countByCliente(int idCliente) throws DAOException;
    int countNoVendidosByTipo(String tipo) throws DAOException;
}
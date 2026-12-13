package cl.elprofecarreno.app.dao;

import cl.elprofecarreno.app.dao.entity.Cliente;
import cl.elprofecarreno.app.dao.excepcion.DAOException;
import cl.elprofecarreno.app.conexion.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAOImpl implements ClienteDAO {

    @Override public List<Cliente> findAll() throws DAOException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT id_cliente, rut, nombre_completo, telefono FROM cliente");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) clientes.add(map(rs));
        } catch (SQLException e) {
            throw new DAOException("Error al listar clientes", e);
        }
        return clientes;
    }

    @Override public Optional<Cliente> findByRut(String rut) throws DAOException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT id_cliente, rut, nombre_completo, telefono FROM cliente WHERE rut = ?")) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DAOException("Error al buscar cliente", e);
        }
    }

    @Override public Cliente saveOrGet(Cliente cliente) throws DAOException {
        Optional<Cliente> existente = findByRut(cliente.getRut());
        if (existente.isPresent()) return existente.get();

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)",
                     new String[]{"id_cliente"})) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) cliente.setId(keys.getInt(1));
            }
            return cliente;
        } catch (SQLException e) {
            throw new DAOException("Error al guardar cliente", e);
        }
    }

    private Cliente map(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("rut"), rs.getString("nombre_completo"), rs.getString("telefono"));
        cliente.setId(rs.getInt("id_cliente"));
        return cliente;
    }
}

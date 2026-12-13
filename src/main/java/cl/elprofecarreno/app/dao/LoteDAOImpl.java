package cl.elprofecarreno.app.dao;

import cl.elprofecarreno.app.conexion.ConexionBD;
import cl.elprofecarreno.app.dao.entity.*;
import cl.elprofecarreno.app.dao.excepcion.DAOException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoteDAOImpl implements LoteDAO {

    private static final String SQL_SELECT =
        "SELECT l.*, c.rut, c.nombre_completo, c.telefono " +
        "FROM lote l JOIN cliente c ON c.id_cliente = l.id_cliente ";

    @Override public List<Lote> findAll() throws DAOException {
        List<Lote> out = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT + "ORDER BY l.id_lote");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(map(rs));
        } catch (Exception ex) { throw new DAOException("Error al listar lotes", ex); }
        return out;
    }

    @Override public Optional<Lote> findById(int id) throws DAOException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT + "WHERE l.id_lote = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (Exception ex) { throw new DAOException("Error al buscar lote", ex); }
    }

    @Override public Optional<Lote> findByCodigo(String codigo) throws DAOException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT + "WHERE l.codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (Exception ex) { throw new DAOException("Error al buscar lote por codigo", ex); }
    }

    @Override public void save(Lote lote) throws DAOException {
        String sql = "INSERT INTO lote (codigo, nombre_producto, peso_neto_gramos, porcentaje_cacao, " +
                     "precio_base, estado, tipo, id_cliente, cantidad_azucar_gramos, tipo_azucar, " +
                     "edulcorante, nivel_dulzor) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, new String[]{"id_lote"})) {
            bindLote(ps, lote);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) lote.setId(keys.getInt(1));
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1)
                throw new DAOException("El codigo " + lote.getCodigo() + " ya existe.", ex);
            throw new DAOException("Error al guardar el lote", ex);
        }
    }

    @Override public void update(Lote lote) throws DAOException {
        // C5: el codigo NO se actualiza
        String sql = "UPDATE lote SET nombre_producto=?, peso_neto_gramos=?, porcentaje_cacao=?, " +
                     "precio_base=?, estado=?, id_cliente=?, cantidad_azucar_gramos=?, tipo_azucar=?, " +
                     "edulcorante=?, nivel_dulzor=? WHERE id_lote=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, lote.getNombreProducto());
            ps.setInt   (i++, lote.getPesoNetoGramos());
            ps.setInt   (i++, lote.getPorcentajeCacao());
            ps.setDouble(i++, lote.getPrecioBase());
            ps.setString(i++, lote.getEstado().getEtiqueta());
            ps.setInt   (i++, lote.getCliente().getId());
            if (lote instanceof LoteConAzucar la) {
                ps.setInt   (i++, la.getCantidadAzucarGramos());
                ps.setString(i++, la.getTipoAzucar().getValor());
                ps.setNull  (i++, Types.VARCHAR);
                ps.setNull  (i++, Types.INTEGER);
            } else {
                LoteSinAzucar ls = (LoteSinAzucar) lote;
                ps.setNull  (i++, Types.INTEGER);
                ps.setNull  (i++, Types.VARCHAR);
                ps.setString(i++, ls.getEdulcorante().getValor());
                ps.setInt   (i++, ls.getNivelDulzor());
            }
            ps.setInt(i++, lote.getId());
            if (ps.executeUpdate() == 0)
                throw new DAOException("El lote no existe o fue eliminado.");
        } catch (SQLException ex) { throw new DAOException("Error al actualizar el lote", ex); }
    }

    @Override public void delete(int id) throws DAOException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM lote WHERE id_lote = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception ex) { throw new DAOException("Error al eliminar el lote", ex); }
    }

    @Override public int countByCliente(int idCliente) throws DAOException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT COUNT(*) FROM lote WHERE id_cliente = ?")) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        } catch (Exception ex) { throw new DAOException("Error al contar lotes por cliente", ex); }
    }

    @Override public int countNoVendidosByTipo(String tipo) throws DAOException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT COUNT(*) FROM lote WHERE tipo = ? AND estado <> 'Vendido'")) {
            ps.setString(1, tipo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        } catch (Exception ex) { throw new DAOException("Error al contar lotes por tipo", ex); }
    }

    private void bindLote(PreparedStatement ps, Lote lote) throws SQLException {
        int i = 1;
        ps.setString(i++, lote.getCodigo());
        ps.setString(i++, lote.getNombreProducto());
        ps.setInt   (i++, lote.getPesoNetoGramos());
        ps.setInt   (i++, lote.getPorcentajeCacao());
        ps.setDouble(i++, lote.getPrecioBase());
        ps.setString(i++, lote.getEstado().getEtiqueta());
        ps.setString(i++, lote.getTipo());
        ps.setInt   (i++, lote.getCliente().getId());
        if (lote instanceof LoteConAzucar la) {
            ps.setInt   (i++, la.getCantidadAzucarGramos());
            ps.setString(i++, la.getTipoAzucar().getValor());
            ps.setNull  (i++, Types.VARCHAR);
            ps.setNull  (i++, Types.INTEGER);
        } else {
            LoteSinAzucar ls = (LoteSinAzucar) lote;
            ps.setNull  (i++, Types.INTEGER);
            ps.setNull  (i++, Types.VARCHAR);
            ps.setString(i++, ls.getEdulcorante().getValor());
            ps.setInt   (i++, ls.getNivelDulzor());
        }
    }

    private Lote map(ResultSet rs) throws SQLException {
        Cliente c = new Cliente(rs.getString("rut"), rs.getString("nombre_completo"), rs.getString("telefono"));
        c.setId(rs.getInt("id_cliente"));

        Lote lote;
        if (LoteConAzucar.TIPO.equals(rs.getString("tipo"))) {
            lote = new LoteConAzucar(rs.getString("codigo"), rs.getString("nombre_producto"),
                    rs.getInt("peso_neto_gramos"), rs.getInt("porcentaje_cacao"),
                    rs.getDouble("precio_base"), c,
                    rs.getInt("cantidad_azucar_gramos"),
                    TipoAzucar.fromValor(rs.getString("tipo_azucar")));
        } else {
            lote = new LoteSinAzucar(rs.getString("codigo"), rs.getString("nombre_producto"),
                    rs.getInt("peso_neto_gramos"), rs.getInt("porcentaje_cacao"),
                    rs.getDouble("precio_base"), c,
                    Edulcorante.fromValor(rs.getString("edulcorante")),
                    rs.getInt("nivel_dulzor"));
        }
        lote.setId(rs.getInt("id_lote"));
        lote.setEstado(EstadoLote.fromEtiqueta(rs.getString("estado")));
        return lote;
    }
}
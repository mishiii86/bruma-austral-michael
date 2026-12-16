package cl.brumaaustral.dao;

import cl.brumaaustral.exception.PersistenciaException;
import cl.brumaaustral.model.Cliente;
import cl.brumaaustral.model.EstadoPedido;
import cl.brumaaustral.model.OrigenCafe;
import cl.brumaaustral.model.PedidoCafe;
import cl.brumaaustral.model.PedidoCapsulas;
import cl.brumaaustral.model.PedidoGrano;
import cl.brumaaustral.model.PedidoMolido;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PedidoDAOImpl implements PedidoDAO {

    private static final String SELECT_BASE =
            "SELECT p.codigo, p.tipo_pedido, p.nombre_variedad, p.origen, p.intensidad, p.estado, " +
            "c.rut, c.nombre_completo, c.telefono, c.correo, " +
            "pg.peso_gramos, pg.nivel_tueste, " +
            "pm.cantidad_bolsas, pm.tipo_molienda, " +
            "pc.cantidad_cajas, pc.compatibilidad " +
            "FROM pedidos p " +
            "INNER JOIN clientes c ON p.cliente_rut = c.rut " +
            "LEFT JOIN pedidos_grano pg ON p.codigo = pg.codigo " +
            "LEFT JOIN pedidos_molido pm ON p.codigo = pm.codigo " +
            "LEFT JOIN pedidos_capsulas pc ON p.codigo = pc.codigo ";

    @Override
    public List<PedidoCafe> listarTodos() throws PersistenciaException {
        List<PedidoCafe> pedidos = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY p.codigo ASC";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                pedidos.add(mapearPedido(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los pedidos desde MySQL.", e);
        }
        return pedidos;
    }

    @Override
    public Optional<PedidoCafe> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = SELECT_BASE + "WHERE p.codigo = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearPedido(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el pedido " + codigo, e);
        }
        return Optional.empty();
    }

    @Override
    public int contarPorCliente(String rutCliente) throws PersistenciaException {
        String sql = "SELECT COUNT(*) AS total FROM pedidos WHERE cliente_rut = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rutCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar pedidos del cliente " + rutCliente, e);
        }
        return 0;
    }

    @Override
    public void insertar(PedidoCafe pedido) throws PersistenciaException {
        String sqlPedido = "INSERT INTO pedidos (codigo, tipo_pedido, nombre_variedad, origen, intensidad, estado, cliente_rut) " +
                           "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlPedido)) {
                ps.setString(1, pedido.getCodigo());
                ps.setString(2, obtenerTipoBD(pedido));
                ps.setString(3, pedido.getNombreVariedad());
                ps.setString(4, pedido.getOrigen().getEtiqueta());
                ps.setInt(5, pedido.getIntensidad());
                ps.setString(6, pedido.getEstado().getEtiqueta());
                ps.setString(7, pedido.getCliente().getRut());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo insertar el pedido principal.");
                }
            }

            insertarDetalleSubtipo(conn, pedido);
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Error en rollback: " + ex.getMessage());
                }
            }
            throw new PersistenciaException("Error al insertar el pedido: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
    }

    @Override
    public void actualizar(PedidoCafe pedido) throws PersistenciaException {
        String sqlPedido = "UPDATE pedidos SET tipo_pedido = ?, nombre_variedad = ?, origen = ?, " +
                           "intensidad = ?, estado = ?, cliente_rut = ? WHERE codigo = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlPedido)) {
                ps.setString(1, obtenerTipoBD(pedido));
                ps.setString(2, pedido.getNombreVariedad());
                ps.setString(3, pedido.getOrigen().getEtiqueta());
                ps.setInt(4, pedido.getIntensidad());
                ps.setString(5, pedido.getEstado().getEtiqueta());
                ps.setString(6, pedido.getCliente().getRut());
                ps.setString(7, pedido.getCodigo());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró el pedido a actualizar: " + pedido.getCodigo());
                }
            }
            
            limpiarSubtablas(conn, pedido.getCodigo());
            insertarDetalleSubtipo(conn, pedido);

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Error en rollback: " + ex.getMessage());
                }
            }
            throw new PersistenciaException("Error al actualizar el pedido: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM pedidos WHERE codigo = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el pedido con código " + codigo);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el pedido: " + e.getMessage(), e);
        }
    }

    private void limpiarSubtablas(Connection conn, String codigo) throws SQLException {
        String[] tablas = {"pedidos_grano", "pedidos_molido", "pedidos_capsulas"};
        for (String tabla : tablas) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM " + tabla + " WHERE codigo = ?")) {
                ps.setString(1, codigo);
                ps.executeUpdate();
            }
        }
    }

    private void insertarDetalleSubtipo(Connection conn, PedidoCafe pedido) throws SQLException {
        if (pedido instanceof PedidoGrano grano) {
            String sql = "INSERT INTO pedidos_grano (codigo, peso_gramos, nivel_tueste) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, grano.getCodigo());
                ps.setInt(2, grano.getPesoGramos());
                ps.setString(3, grano.getNivelTueste());
                ps.executeUpdate();
            }
        } else if (pedido instanceof PedidoMolido molido) {
            String sql = "INSERT INTO pedidos_molido (codigo, cantidad_bolsas, tipo_molienda) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, molido.getCodigo());
                ps.setInt(2, molido.getCantidadBolsas());
                ps.setString(3, molido.getTipoMolienda());
                ps.executeUpdate();
            }
        } else if (pedido instanceof PedidoCapsulas capsulas) {
            String sql = "INSERT INTO pedidos_capsulas (codigo, cantidad_cajas, compatibilidad) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, capsulas.getCodigo());
                ps.setInt(2, capsulas.getCantidadCajas());
                ps.setString(3, capsulas.getCompatibilidad());
                ps.executeUpdate();
            }
        }
    }

    private String obtenerTipoBD(PedidoCafe pedido) {
        if (pedido instanceof PedidoGrano) return "GRANO";
        if (pedido instanceof PedidoMolido) return "MOLIDO";
        return "CAPSULAS";
    }

    private PedidoCafe mapearPedido(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono"),
                rs.getString("correo")
        );

        String codigo = rs.getString("codigo");
        String variedad = rs.getString("nombre_variedad");
        OrigenCafe origen = OrigenCafe.desdeEtiqueta(rs.getString("origen"));
        int intensidad = rs.getInt("intensidad");
        EstadoPedido estado = EstadoPedido.desdeEtiqueta(rs.getString("estado"));
        String tipo = rs.getString("tipo_pedido");

        return switch (tipo) {
            case "GRANO" -> new PedidoGrano(
                    codigo, variedad, origen, intensidad, estado, cliente,
                    rs.getInt("peso_gramos"), rs.getString("nivel_tueste")
            );
            case "MOLIDO" -> new PedidoMolido(
                    codigo, variedad, origen, intensidad, estado, cliente,
                    rs.getInt("cantidad_bolsas"), rs.getString("tipo_molienda")
            );
            case "CAPSULAS" -> new PedidoCapsulas(
                    codigo, variedad, origen, intensidad, estado, cliente,
                    rs.getInt("cantidad_cajas"), rs.getString("compatibilidad")
            );
            default -> throw new SQLException("Tipo de pedido desconocido en BD: " + tipo);
        };
    }
}

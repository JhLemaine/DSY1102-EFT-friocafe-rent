package cl.duoc.friocafe.persistence;

import cl.duoc.friocafe.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EquipoDAOImpl implements IEquipoDAO {

    @Override
    public List<EquipoArriendo> listarTodos() throws SQLException {
        List<EquipoArriendo> lista = new ArrayList<>();
        String sql = "SELECT e.*, c.nombre AS nombre_cliente, c.telefono AS tel_cliente\n" +
                     "FROM equipo_arriendo e\n" +
                     "INNER JOIN cliente c ON e.rut_cliente = c.rut\n" +
                     "ORDER BY e.codigo ASC\n";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cli = new Cliente(
                        rs.getString("rut_cliente"),
                        rs.getString("nombre_cliente"),
                        rs.getString("tel_cliente")
                );

                String codigo = rs.getString("codigo");
                String tipo = rs.getString("tipo_equipo");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");
                int dias = rs.getInt("dias_arriendo");
                EstadoArriendo estado = EstadoArriendo.valueOf(rs.getString("estado"));

                if ("CONGELADOR".equals(tipo)) {
                    lista.add(new CongeladorBebidas(
                            codigo, marca, modelo, dias, estado, cli,
                            rs.getInt("capacidad_litros"),
                            rs.getString("tipo_puerta")
                    ));
                } else {
                    lista.add(new MaquinaCafe(
                            codigo, marca, modelo, dias, estado, cli,
                            rs.getInt("cantidad_boquillas"),
                            rs.getBoolean("molinillo_integrado")
                    ));
                }
            }
        }
        return lista;
    }

    @Override
    public List<Cliente> listarClientes() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT rut, nombre, telefono FROM cliente ORDER BY nombre ASC";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono")));
            }
        }
        return clientes;
    }

    private void guardarOActualizarCliente(Connection conn, Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?)\n" +
                     "ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), telefono = VALUES(telefono)\n";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate();
        }
    }

    @Override
    public boolean insertar(EquipoArriendo equipo) throws SQLException {
        String sql = "INSERT INTO equipo_arriendo\n" +
                     "(codigo, tipo_equipo, marca, modelo, dias_arriendo, estado, rut_cliente,\n" +
                     " capacidad_litros, tipo_puerta, cantidad_boquillas, molinillo_integrado)\n" +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)\n";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                guardarOActualizarCliente(conn, equipo.getCliente());
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    setParametrosEquipo(ps, equipo, true);
                    int filas = ps.executeUpdate();
                    conn.commit();
                    return filas > 0;
                }
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    @Override
    public boolean actualizar(EquipoArriendo equipo) throws SQLException {
        String sql = "UPDATE equipo_arriendo SET\n" +
                     "tipo_equipo = ?, marca = ?, modelo = ?, dias_arriendo = ?, estado = ?, rut_cliente = ?,\n" +
                     "capacidad_litros = ?, tipo_puerta = ?, cantidad_boquillas = ?, molinillo_integrado = ?\n" +
                     "WHERE codigo = ?\n";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                guardarOActualizarCliente(conn, equipo.getCliente());
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    setParametrosEquipo(ps, equipo, false);
                    int filas = ps.executeUpdate();
                    conn.commit();
                    return filas > 0;
                }
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    private void setParametrosEquipo(PreparedStatement ps, EquipoArriendo eq, boolean esInsert) throws SQLException {
        int idx = 1;
        if (esInsert) {
            ps.setString(idx++, eq.getCodigo());
        }
        if (eq instanceof CongeladorBebidas c) {
            ps.setString(idx++, "CONGELADOR");
            ps.setString(idx++, c.getMarca());
            ps.setString(idx++, c.getModelo());
            ps.setInt(idx++, c.getDiasArriendo());
            ps.setString(idx++, c.getEstado().name());
            ps.setString(idx++, c.getCliente().getRut());
            ps.setInt(idx++, c.getCapacidadLitros());
            ps.setString(idx++, c.getTipoPuerta());
            ps.setNull(idx++, Types.INTEGER);
            ps.setNull(idx++, Types.BOOLEAN);
        } else if (eq instanceof MaquinaCafe m) {
            ps.setString(idx++, "CAFETERA");
            ps.setString(idx++, m.getMarca());
            ps.setString(idx++, m.getModelo());
            ps.setInt(idx++, m.getDiasArriendo());
            ps.setString(idx++, m.getEstado().name());
            ps.setString(idx++, m.getCliente().getRut());
            ps.setNull(idx++, Types.INTEGER);
            ps.setNull(idx++, Types.VARCHAR);
            ps.setInt(idx++, m.getCantidadBoquillas());
            ps.setBoolean(idx++, m.isTieneMolinilloIntegrado());
        }
        if (!esInsert) {
            ps.setString(idx, eq.getCodigo());
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM equipo_arriendo WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws SQLException {
        String sql = "SELECT 1 FROM equipo_arriendo WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
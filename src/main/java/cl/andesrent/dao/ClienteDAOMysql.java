package cl.andesrent.dao;

import cl.andesrent.excepcion.PersistenciaExcepcion;
import cl.andesrent.modelo.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAOMysql implements ClienteDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE cliente SET nombre_completo = ?, telefono = ? WHERE rut = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM cliente WHERE rut = ?";
    private static final String SQL_BUSCAR =
            "SELECT rut, nombre_completo, telefono FROM cliente WHERE rut = ?";
    private static final String SQL_LISTAR =
            "SELECT rut, nombre_completo, telefono FROM cliente ORDER BY nombre_completo";
    private static final String SQL_EXISTE = "SELECT 1 FROM cliente WHERE rut = ?";
    private static final String SQL_TIENE_ARRIENDOS = "SELECT 1 FROM arriendo WHERE rut_cliente = ?";

    private final ConexionBD conexionBD;

    public ClienteDAOMysql(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaExcepcion {
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            verificarFilas(ps.executeUpdate(), "insertar el cliente " + cliente.getRut());
        } catch (SQLException e) {
            throw new PersistenciaExcepcion("No se pudo registrar el cliente " + cliente.getRut(), e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaExcepcion {
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getRut());
            verificarFilas(ps.executeUpdate(), "actualizar el cliente " + cliente.getRut());
        } catch (SQLException e) {
            throw new PersistenciaExcepcion("No se pudo actualizar el cliente " + cliente.getRut(), e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaExcepcion {
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, rut);
            verificarFilas(ps.executeUpdate(), "eliminar el cliente " + rut);
        } catch (SQLException e) {
            throw new PersistenciaExcepcion("No se pudo eliminar el cliente " + rut, e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorRut(String rut) throws PersistenciaExcepcion {
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaExcepcion("No se pudo buscar el cliente " + rut, e);
        }
    }

    @Override
    public List<Cliente> listarTodos() throws PersistenciaExcepcion {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaExcepcion("No se pudo obtener la lista de clientes", e);
        }
        return clientes;
    }

    @Override
    public boolean existe(String rut) throws PersistenciaExcepcion {
        return hayFilas(SQL_EXISTE, rut, "verificar el cliente " + rut);
    }

    @Override
    public boolean tieneArriendos(String rut) throws PersistenciaExcepcion {
        return hayFilas(SQL_TIENE_ARRIENDOS, rut, "consultar los arriendos del cliente " + rut);
    }

    private boolean hayFilas(String sql, String rut, String operacion) throws PersistenciaExcepcion {
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaExcepcion("No se pudo " + operacion, e);
        }
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                rs.getString("telefono"));
    }

    private void verificarFilas(int filasAfectadas, String operacion) throws SQLException {
        if (filasAfectadas != 1) {
            throw new SQLException("Se esperaba afectar 1 fila al " + operacion
                    + " pero se afectaron " + filasAfectadas);
        }
    }
}


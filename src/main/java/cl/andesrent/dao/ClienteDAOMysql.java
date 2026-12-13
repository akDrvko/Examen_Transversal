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
}

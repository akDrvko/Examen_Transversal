package cl.andesrent.dao;


import cl.andesrent.excepcion.PersistenciaExcepcion;
import cl.andesrent.modelo.Arriendo;
import cl.andesrent.modelo.Bicicleta;
import cl.andesrent.modelo.Carpa;
import cl.andesrent.modelo.Cliente;
import cl.andesrent.modelo.Estado;
import cl.andesrent.modelo.Kayak;
import cl.andesrent.modelo.Temporada;
import cl.andesrent.modelo.TipoBicicleta;
import cl.andesrent.modelo.UsoKayak;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ArriendoDAOMysql {

    private static final String SQL_SELECT_BASE =
            "SELECT a.codigo, a.marca, a.modelo, a.dias_arriendo, a.estado, "
                    + "c.rut, c.nombre_completo, c.telefono, "
                    + "ca.capacidad_personas, ca.temporada, "
                    + "b.tamano_aro, b.tipo_bicicleta, "
                    + "k.cantidad_remeros, k.uso "
                    + "FROM arriendo a "
                    + "JOIN cliente c ON c.rut = a.rut_cliente "
                    + "LEFT JOIN carpa ca ON ca.codigo = a.codigo "
                    + "LEFT JOIN bicicleta b ON b.codigo = a.codigo "
                    + "LEFT JOIN kayak k ON k.codigo = a.codigo ";
    private static final String SQL_LISTAR = SQL_SELECT_BASE + "ORDER BY a.codigo";
    private static final String SQL_BUSCAR = SQL_SELECT_BASE + "WHERE a.codigo = ?";

    private static final String SQL_INSERTAR =
            "INSERT INTO arriendo (codigo, marca, modelo, dias_arriendo, estado, rut_cliente) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE arriendo SET marca = ?, modelo = ?, dias_arriendo = ?, rut_cliente = ? "
                    + "WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_ESTADO =
            "UPDATE arriendo SET estado = ? WHERE codigo = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM arriendo WHERE codigo = ?";
    private static final String SQL_EXISTE = "SELECT 1 FROM arriendo WHERE codigo = ?";
    private static final String SQL_CONTAR_POR_CLIENTE =
            "SELECT COUNT(*) FROM arriendo WHERE rut_cliente = ?";
    private static final String SQL_CONTAR_ACTIVOS_POR_TIPO =
            "SELECT COUNT(*) FROM arriendo WHERE codigo LIKE ? AND estado <> ?";

    private static final String SQL_INSERTAR_CARPA =
            "INSERT INTO carpa (codigo, capacidad_personas, temporada) VALUES (?, ?, ?)";
    private static final String SQL_ACTUALIZAR_CARPA =
            "UPDATE carpa SET capacidad_personas = ?, temporada = ? WHERE codigo = ?";
    private static final String SQL_INSERTAR_BICICLETA =
            "INSERT INTO bicicleta (codigo, tamano_aro, tipo_bicicleta) VALUES (?, ?, ?)";
    private static final String SQL_ACTUALIZAR_BICICLETA =
            "UPDATE bicicleta SET tamano_aro = ?, tipo_bicicleta = ? WHERE codigo = ?";
    private static final String SQL_INSERTAR_KAYAK =
            "INSERT INTO kayak (codigo, cantidad_remeros, uso) VALUES (?, ?, ?)";
    private static final String SQL_ACTUALIZAR_KAYAK =
            "UPDATE kayak SET cantidad_remeros = ?, uso = ? WHERE codigo = ?";

    private final ConexionBD conexionBD;

    public ArriendoDAOMySQL(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    @Override
    public void insertar(Arriendo arriendo) throws PersistenciaExcepcion {
        Connection con = null;
        try {
            con = conexionBD.obtenerConexion();
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
                ps.setString(1, arriendo.getCodigo());
                ps.setString(2, arriendo.getMarca());
                ps.setString(3, arriendo.getModelo());
                ps.setInt(4, arriendo.getDiasArriendo());
                ps.setString(5, arriendo.getEstado().getEtiqueta());
                ps.setString(6, arriendo.getCliente().getRut());
                verificarFilas(ps.executeUpdate(), "insertar el arriendo " + arriendo.getCodigo());
            }
            guardarDetalle(con, arriendo, true);
            con.commit();
        } catch (SQLException e) {
            revertir(con);
            throw new PersistenciaExcepcion(
                    "No se pudo registrar el arriendo " + arriendo.getCodigo(), e);
        } finally {
            conexionBD.cerrar(con);
        }
    }

    @Override
    public void actualizar(Arriendo arriendo) throws PersistenciaExcepcion {
        Connection con = null;
        try {
            con = conexionBD.obtenerConexion();
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
                ps.setString(1, arriendo.getMarca());
                ps.setString(2, arriendo.getModelo());
                ps.setInt(3, arriendo.getDiasArriendo());
                ps.setString(4, arriendo.getCliente().getRut());
                ps.setString(5, arriendo.getCodigo());
                verificarFilas(ps.executeUpdate(), "actualizar el arriendo " + arriendo.getCodigo());
            }
            guardarDetalle(con, arriendo, false);
            con.commit();
        } catch (SQLException e) {
            revertir(con);
            throw new PersistenciaExcepcion(
                    "No se pudo actualizar el arriendo " + arriendo.getCodigo(), e);
        } finally {
            conexionBD.cerrar(con);
        }
    }

    @Override
    public void actualizarEstado(String codigo, Estado estado) throws PersistenciaExcepcion {
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
            ps.setString(1, estado.getEtiqueta());
            ps.setString(2, codigo);
            verificarFilas(ps.executeUpdate(), "cambiar el estado del arriendo " + codigo);
        } catch (SQLException e) {
            throw new PersistenciaExcepcion("No se pudo cambiar el estado del arriendo " + codigo, e);
        }
    }
}

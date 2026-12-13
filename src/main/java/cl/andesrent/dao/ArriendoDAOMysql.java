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

public class ArriendoDAOMysql implements ArriendoDAO {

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

    public ArriendoDAOMysql(ConexionBD conexionBD) { this.conexionBD = conexionBD; }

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

    @Override
    public void eliminar(String codigo) throws PersistenciaExcepcion {

        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            verificarFilas(ps.executeUpdate(), "eliminar el arriendo " + codigo);
        } catch (SQLException e) {
            throw new PersistenciaExcepcion("No se pudo eliminar el arriendo " + codigo, e);
        }
    }

    @Override
    public Optional<Arriendo> buscarPorCodigo(String codigo) throws PersistenciaExcepcion {
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaExcepcion("No se pudo buscar el arriendo " + codigo, e);
        }
    }

    @Override
    public List<Arriendo> listarTodos() throws PersistenciaExcepcion {
        List<Arriendo> arriendos = new ArrayList<>();
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                arriendos.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaExcepcion("No se pudo obtener la lista de arriendos", e);
        }
        return arriendos;
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaExcepcion {
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaExcepcion("No se pudo verificar el código " + codigo, e);
        }
    }

    @Override
    public int contarPorCliente(String rut) throws PersistenciaExcepcion {
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_CONTAR_POR_CLIENTE)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaExcepcion("No se pudo contar los arriendos del cliente " + rut, e);
        }
    }

    @Override
    public int contarActivosPorTipo(String prefijo) throws PersistenciaExcepcion {
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_CONTAR_ACTIVOS_POR_TIPO)) {
            ps.setString(1, prefijo + "-%");
            ps.setString(2, Estado.DEVUELTO.getEtiqueta());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaExcepcion("No se pudo contar los equipos activos de tipo " + prefijo, e);
        }
    }

    private void guardarDetalle(Connection con, Arriendo arriendo, boolean nuevo)
            throws SQLException {
        if (arriendo instanceof Carpa) {
            Carpa carpa = (Carpa) arriendo;
            try (PreparedStatement ps = con.prepareStatement(
                    nuevo ? SQL_INSERTAR_CARPA : SQL_ACTUALIZAR_CARPA)) {
                if (nuevo) {
                    ps.setString(1, carpa.getCodigo());
                    ps.setInt(2, carpa.getCapacidadPersonas());
                    ps.setString(3, carpa.getTemporada().getEtiqueta());
                } else {
                    ps.setInt(1, carpa.getCapacidadPersonas());
                    ps.setString(2, carpa.getTemporada().getEtiqueta());
                    ps.setString(3, carpa.getCodigo());
                }
                verificarFilas(ps.executeUpdate(), "guardar los datos de la carpa " + carpa.getCodigo());
            }
        } else if (arriendo instanceof Bicicleta) {
            Bicicleta bici = (Bicicleta) arriendo;
            try (PreparedStatement ps = con.prepareStatement(
                    nuevo ? SQL_INSERTAR_BICICLETA : SQL_ACTUALIZAR_BICICLETA)) {
                if (nuevo) {
                    ps.setString(1, bici.getCodigo());
                    ps.setInt(2, bici.getTamanoAro());
                    ps.setString(3, bici.getTipoBicicleta().getEtiqueta());
                } else {
                    ps.setInt(1, bici.getTamanoAro());
                    ps.setString(2, bici.getTipoBicicleta().getEtiqueta());
                    ps.setString(3, bici.getCodigo());
                }
                verificarFilas(ps.executeUpdate(), "guardar los datos de la bicicleta " + bici.getCodigo());
            }
        } else if (arriendo instanceof Kayak) {
            Kayak kayak = (Kayak) arriendo;
            try (PreparedStatement ps = con.prepareStatement(
                    nuevo ? SQL_INSERTAR_KAYAK : SQL_ACTUALIZAR_KAYAK)) {
                if (nuevo) {
                    ps.setString(1, kayak.getCodigo());
                    ps.setInt(2, kayak.getCantidadRemeros());
                    ps.setString(3, kayak.getUso().getEtiqueta());
                } else {
                    ps.setInt(1, kayak.getCantidadRemeros());
                    ps.setString(2, kayak.getUso().getEtiqueta());
                    ps.setString(3, kayak.getCodigo());
                }
                verificarFilas(ps.executeUpdate(), "guardar los datos del kayak " + kayak.getCodigo());
            }
        } else {
            throw new SQLException("Tipo de arriendo no soportado: " + arriendo.getClass().getName());
        }
    }

    private Arriendo mapear(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int dias = rs.getInt("dias_arriendo");
        Estado estado = Estado.desdeEtiqueta(rs.getString("estado"));
        Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                rs.getString("telefono"));

        String prefijo = codigo.substring(0, 3);
        if (Carpa.PREFIJO.equals(prefijo)) {
            return new Carpa(codigo, marca, modelo, dias, estado, cliente,
                    rs.getInt("capacidad_personas"),
                    Temporada.desdeEtiqueta(rs.getString("temporada")));
        }
        if (Bicicleta.PREFIJO.equals(prefijo)) {
            return new Bicicleta(codigo, marca, modelo, dias, estado, cliente,
                    rs.getInt("tamano_aro"),
                    TipoBicicleta.desdeEtiqueta(rs.getString("tipo_bicicleta")));
        }
        if (Kayak.PREFIJO.equals(prefijo)) {
            return new Kayak(codigo, marca, modelo, dias, estado, cliente,
                    rs.getInt("cantidad_remeros"),
                    UsoKayak.desdeEtiqueta(rs.getString("uso")));
        }
        throw new SQLException("Prefijo de código desconocido: " + codigo);
    }

    private void verificarFilas(int filasAfectadas, String operacion) throws SQLException {
        if (filasAfectadas != 1) {
            throw new SQLException("Se esperaba afectar 1 fila al " + operacion
                    + " pero se afectaron " + filasAfectadas);
        }
    }

    private void revertir(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException e) {
                System.err.println("No se pudo revertir la transacción: " + e.getMessage());
            }
        }
    }

}

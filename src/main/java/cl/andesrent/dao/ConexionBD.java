package cl.andesrent.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL_POR_DEFECTO =
            "jdbc:mysql://localhost:3306/andes_rent?useSSL=false&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=America/Santiago";
    private static final String USUARIO_POR_DEFECTO = "root";
    private static final String CLAVE_POR_DEFECTO = "root";

    private final String url;
    private final String usuario;
    private final String clave;

    public ConexionBD() {
        this.url = System.getenv().getOrDefault("ANDESRENT_DB_URL", URL_POR_DEFECTO);
        this.usuario = System.getenv().getOrDefault("ANDESRENT_DB_USER", USUARIO_POR_DEFECTO);
        this.clave = System.getenv().getOrDefault("ANDESRENT_DB_PASSWORD", CLAVE_POR_DEFECTO);
    }

    public Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }

    public void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
package cl.andesrent;

import cl.andesrent.controlador.MainController;
import cl.andesrent.dao.ArriendoDAO;
import cl.andesrent.dao.ArriendoDAOMySQL;
import cl.andesrent.dao.ClienteDAO;
import cl.andesrent.dao.ClienteDAOMySQL;
import cl.andesrent.dao.ConexionBD;
import cl.andesrent.repositorio.ArriendoRepository;
import cl.andesrent.repositorio.ClienteRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application{

    public static final String RUTA_VISTAS = "/cl/andesrent/vista/";

    @Override
    public void start(Stage escenario) throws IOException {

        ConexionBD conexionBD = new ConexionBD();
        ArriendoDAO arriendoDAO = new ArriendoDAOMySQL(conexionBD);
        ClienteDAO clienteDAO = new ClienteDAOMySQL(conexionBD);
        ArriendoRepository arriendoRepository = new ArriendoRepository(arriendoDAO);
        ClienteRepository clienteRepository = new ClienteRepository(clienteDAO);

        FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA_VISTAS + "MainView.fxml"));
        Parent raiz = loader.load();
        MainController controlador = loader.getController();
        controlador.setRepositorios(arriendoRepository, clienteRepository);

        Scene escena = new Scene(raiz);
        escena.getStylesheets().add(getClass().getResource(RUTA_VISTAS + "estilos.css").toExternalForm());
        escenario.setTitle("Andes Rent - Arriendo de equipos outdoor");
        escenario.setScene(escena);
        escenario.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}



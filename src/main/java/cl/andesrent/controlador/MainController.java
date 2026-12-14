package cl.andesrent.controlador;

import cl.andesrent.MainApp;
import cl.andesrent.excepcion.PersistenciaExcepcion;
import cl.andesrent.excepcion.ReglaNegocioExcepcion;
import cl.andesrent.modelo.Arriendo;
import cl.andesrent.modelo.ConGarantia;
import cl.andesrent.modelo.Estado;
import cl.andesrent.repositorio.ArriendoRepository;
import cl.andesrent.repositorio.ClienteRepository;
import cl.andesrent.util.Formato;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    private static final String TODOS = "Todos";

    @FXML private TextField txtFiltro;
    @FXML private ComboBox<String> cmbEstadoFiltro;
    @FXML private TableView<Arriendo> tablaArriendos;
    @FXML private TableColumn<Arriendo, String> colCodigo;
    @FXML private TableColumn<Arriendo, String> colTipo;
    @FXML private TableColumn<Arriendo, String> colMarca;
    @FXML private TableColumn<Arriendo, String> colModelo;
    @FXML private TableColumn<Arriendo, String> colDetalle;
    @FXML private TableColumn<Arriendo, Integer> colDias;
    @FXML private TableColumn<Arriendo, String> colEstado;
    @FXML private TableColumn<Arriendo, String> colCliente;
    @FXML private TableColumn<Arriendo, Integer> colCosto;
    @FXML private TableColumn<Arriendo, String> colGarantia;
    @FXML private Button btnEditar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnEliminar;
    @FXML private Label lblResumen;

    private final ObservableList<Arriendo> datos = FXCollections.observableArrayList();
    private FilteredList<Arriendo> filtrados;

    private ArriendoRepository arriendoRepository;
    private ClienteRepository clienteRepository;

    @FXML
    private void initialize() {
        configurarColumnas();

        cmbEstadoFiltro.getItems().add(TODOS);
        for (Estado estado : Estado.values()) {
            cmbEstadoFiltro.getItems().add(estado.getEtiqueta());
        }
        cmbEstadoFiltro.setValue(TODOS);

        filtrados = new FilteredList<>(datos, a -> true);
        SortedList<Arriendo> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaArriendos.comparatorProperty());
        tablaArriendos.setItems(ordenados);

        txtFiltro.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
        cmbEstadoFiltro.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());

        tablaArriendos.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, nuevo) -> actualizarBotones());
        actualizarBotones();
        actualizarResumen();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colMarca.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMarca()));
        colModelo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getModelo()));
        colDetalle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDetalle()));
        colDias.setCellValueFactory(d -> new SimpleObjectProperty<Integer>(d.getValue().getDiasArriendo()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().getEtiqueta()));
        colCliente.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getCliente().getNombreCompleto()));

        colCosto.setCellValueFactory(d -> new SimpleObjectProperty<Integer>(d.getValue().calcularCostoTotal()));
        colCosto.setCellFactory(columna -> new TableCell<Arriendo, Integer>() {
            @Override
            protected void updateItem(Integer monto, boolean vacia) {
                super.updateItem(monto, vacia);
                setText(vacia || monto == null ? null : Formato.pesos(monto));
            }
        });

        colGarantia.setCellValueFactory(d -> {
            Arriendo arriendo = d.getValue();
            String texto = (arriendo instanceof ConGarantia)
                    ? Formato.pesos(((ConGarantia) arriendo).calcularGarantia())
                    : "No aplica";
            return new SimpleStringProperty(texto);
        });
    }

    public void setRepositorios(ArriendoRepository arriendoRepository,
                                ClienteRepository clienteRepository) {
        this.arriendoRepository = arriendoRepository;
        this.clienteRepository = clienteRepository;
        recargarDesdeBD();
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Arriendo seleccionado = tablaArriendos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            abrirFormulario(seleccionado);
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Arriendo seleccionado = tablaArriendos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        Estado destino = seleccionado.getEstado().siguiente();
        String pregunta = "¿Cambiar el estado de " + seleccionado.getCodigo() + " de \""
                + seleccionado.getEstado() + "\" a \"" + destino + "\"?";
        if (!confirmar("Avanzar estado", pregunta)) {
            return;
        }
        String codigo = seleccionado.getCodigo();
        try {
            arriendoRepository.avanzarEstado(codigo);
            refrescarTabla(codigo);
        } catch (ReglaNegocioExcepcion e) {
            mostrarAlerta(Alert.AlertType.WARNING, "No se pudo cambiar el estado", e.getMessage());
        } catch (PersistenciaExcepcion e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

}

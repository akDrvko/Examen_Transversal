package cl.andesrent.controlador;

import cl.andesrent.excepcion.PersistenciaExcepcion;
import cl.andesrent.excepcion.ReglaNegocioExcepcion;
import cl.andesrent.excepcion.ValidacionExcepcion;
import cl.andesrent.modelo.Cliente;
import cl.andesrent.repositorio.ClienteRepository;
import cl.andesrent.util.Validador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ClientesController {
    @FXML private TextField txtFiltro;
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private Label lblMensaje;
    @FXML private Button btnEliminar;

    private final ObservableList<Cliente> datos = FXCollections.observableArrayList();
    private FilteredList<Cliente> filtrados;
    private ClienteRepository repositorio;
    private boolean editando = false;

    @FXML
    private void initialize() {
        colRut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRut()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTelefono()));

        filtrados = new FilteredList<>(datos, c -> true);
        SortedList<Cliente> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaClientes.comparatorProperty());
        tablaClientes.setItems(ordenados);

        txtFiltro.textProperty().addListener((obs, anterior, nuevo) -> {
            String texto = nuevo == null ? "" : nuevo.trim().toLowerCase();
            filtrados.setPredicate(c -> texto.isEmpty()
                    || c.getRut().toLowerCase().contains(texto)
                    || c.getNombreCompleto().toLowerCase().contains(texto)
                    || c.getTelefono().contains(texto));
        });

        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo != null) {
                cargarEnFormulario(nuevo);
            }
        });
        limpiarFormulario();
    }

    public void setRepositorio(ClienteRepository repositorio) {
        this.repositorio = repositorio;
        datos.setAll(repositorio.listar());
    }

    @FXML
    private void onGuardar() {
        try {
            String rut = Validador.validarRut(txtRut.getText());
            String nombre = Validador.validarNombre(txtNombre.getText());
            String telefono = Validador.validarTelefono(txtTelefono.getText());
            Cliente cliente = new Cliente(rut, nombre, telefono);

            if (editando) {
                repositorio.modificar(cliente);
            } else {
                repositorio.registrar(cliente);
            }
            datos.setAll(repositorio.listar());
            limpiarFormulario();
            mostrarMensaje("Cliente guardado correctamente.", false);
        } catch (ValidacionExcepcion e) {
            mostrarMensaje(e.getMessage(), true);
        } catch (ReglaNegocioExcepcion e) {
            mostrarMensaje(e.getMessage(), true);
        } catch (PersistenciaExcepcion e) {
            mostrarMensaje("Error de base de datos: " + e.getMessage(), true);
        }
    }

    @FXML
    private void onNuevo() {
        limpiarFormulario();
    }

    @FXML
    private void onEliminar() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar al cliente " + seleccionado.getNombreCompleto() + "?",
                ButtonType.OK, ButtonType.CANCEL);
        confirmacion.setHeaderText(null);
        if (!confirmacion.showAndWait().filter(b -> b == ButtonType.OK).isPresent()) {
            return;
        }
        try {
            repositorio.eliminar(seleccionado.getRut());
            datos.setAll(repositorio.listar());
            limpiarFormulario();
            mostrarMensaje("Cliente eliminado.", false);
        } catch (ReglaNegocioExcepcion e) {
            mostrarMensaje(e.getMessage(), true);
        } catch (PersistenciaExcepcion e) {
            mostrarMensaje("Error de base de datos: " + e.getMessage(), true);
        }
    }

    @FXML
    private void onCerrar() {
        ((Stage) txtRut.getScene().getWindow()).close();
    }

    private void cargarEnFormulario(Cliente cliente) {
        editando = true;
        txtRut.setText(cliente.getRut());
        txtRut.setDisable(true);
        txtNombre.setText(cliente.getNombreCompleto());
        txtTelefono.setText(cliente.getTelefono());
        btnEliminar.setDisable(false);
        lblMensaje.setText("");
    }

    private void limpiarFormulario() {
        editando = false;
        tablaClientes.getSelectionModel().clearSelection();
        txtRut.clear();
        txtRut.setDisable(false);
        txtNombre.clear();
        txtTelefono.clear();
        btnEliminar.setDisable(true);
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblMensaje.setText(texto);
        lblMensaje.getStyleClass().removeAll("mensaje-error", "mensaje-ok");
        lblMensaje.getStyleClass().add(esError ? "mensaje-error" : "mensaje-ok");
    }
}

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

    @FXML
    private void onEliminar() {
        Arriendo seleccionado = tablaArriendos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        if (!confirmar("Eliminar arriendo",
                "¿Eliminar definitivamente el arriendo " + seleccionado.getCodigo() + "?")) {
            return;
        }
        try {
            arriendoRepository.eliminar(seleccionado.getCodigo());
            refrescarTabla(null);
        } catch (PersistenciaExcepcion e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onClientes() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(MainApp.RUTA_VISTAS + "ClientesView.fxml"));
            Parent raiz = loader.load();
            ClientesController controlador = loader.getController();
            controlador.setRepositorio(clienteRepository);
            abrirVentana(raiz, "Clientes");
            recargarDesdeBD();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz",
                    "No se pudo abrir la vista de clientes: " + e.getMessage());
        }
    }

    private void abrirFormulario(Arriendo existente) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(MainApp.RUTA_VISTAS + "FormularioArriendoView.fxml"));
            Parent raiz = loader.load();
            FormularioArriendoController formulario = loader.getController();

            formulario.setClientes(clienteRepository.listar());
            if (existente == null) {
                formulario.setGuardador(arriendoRepository::registrar);
            } else {
                formulario.setGuardador(arriendoRepository::modificar);
                formulario.setArriendo(existente);
            }

            abrirVentana(raiz, existente == null ? "Nuevo arriendo" : "Editar arriendo");

            if (formulario.isGuardado()) {
                refrescarTabla(formulario.getResultado().getCodigo());
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz",
                    "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void abrirVentana(Parent raiz, String titulo) {
        Stage ventana = new Stage();
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.initOwner(tablaArriendos.getScene().getWindow());
        ventana.setTitle(titulo);
        Scene escena = new Scene(raiz);
        escena.getStylesheets().addAll(tablaArriendos.getScene().getStylesheets());
        ventana.setScene(escena);
        ventana.showAndWait();
    }

    private void recargarDesdeBD() {
        try {
            clienteRepository.cargar();
            arriendoRepository.cargar();
        } catch (PersistenciaExcepcion e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo leer la base de datos",
                    e.getMessage() + "\n\nCausa: " + (e.getCause() != null ? e.getCause().getMessage() : "desconocida")
                            + "\n\nRevise que MySQL esté activo y que haya ejecutado sql/andes_rent.sql.");
        }
        refrescarTabla(null);
    }

    private void refrescarTabla(String codigoASeleccionar) {
        datos.setAll(arriendoRepository.listar());
        if (codigoASeleccionar != null) {
            for (Arriendo a : tablaArriendos.getItems()) {
                if (a.getCodigo().equals(codigoASeleccionar)) {
                    tablaArriendos.getSelectionModel().select(a);
                    break;
                }
            }
        }
        actualizarBotones();
        actualizarResumen();
    }

    private void aplicarFiltro() {
        String texto = txtFiltro.getText() == null ? "" : txtFiltro.getText().trim().toLowerCase();
        String estado = cmbEstadoFiltro.getValue();
        filtrados.setPredicate(a -> coincideTexto(a, texto) && coincideEstado(a, estado));
        actualizarResumen();
    }

    private boolean coincideTexto(Arriendo a, String texto) {
        if (texto.isEmpty()) {
            return true;
        }
        String contenido = (a.getCodigo() + " " + a.getTipo() + " " + a.getMarca() + " "
                + a.getModelo() + " " + a.getDetalle() + " " + a.getCliente().getNombreCompleto()
                + " " + a.getCliente().getRut()).toLowerCase();
        return contenido.contains(texto);
    }

    private boolean coincideEstado(Arriendo a, String estado) {
        return estado == null || TODOS.equals(estado) || a.getEstado().getEtiqueta().equals(estado);
    }

    private void actualizarBotones() {
        Arriendo seleccionado = tablaArriendos.getSelectionModel().getSelectedItem();
        boolean hay = seleccionado != null;
        boolean devuelto = hay && seleccionado.getEstado().esFinal();
        btnEditar.setDisable(!hay || devuelto);
        btnAvanzar.setDisable(!hay || devuelto);
        btnEliminar.setDisable(!hay);
        if (hay && !devuelto) {
            btnAvanzar.setText("Marcar como " + seleccionado.getEstado().siguiente());
        } else {
            btnAvanzar.setText("Avanzar estado");
        }
    }

    private void actualizarResumen() {
        if (arriendoRepository == null) {
            lblResumen.setText("");
            return;
        }
        lblResumen.setText("Mostrando " + filtrados.size() + " de " + datos.size()
                + " arriendos  |  Costo total de lo mostrado: "
                + Formato.pesos(ArriendoRepository.sumarCostos(filtrados))
                + "  |  Garantías de arriendos activos: "
                + Formato.pesos(arriendoRepository.calcularGarantiasActivas()));
    }

    private boolean confirmar(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.OK, ButtonType.CANCEL);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        return alerta.showAndWait().filter(boton -> boton == ButtonType.OK).isPresent();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}

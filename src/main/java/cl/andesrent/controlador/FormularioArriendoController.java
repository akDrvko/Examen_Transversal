package cl.andesrent.controlador;

import cl.andesrent.excepcion.PersistenciaExcepcion;
import cl.andesrent.excepcion.ReglaNegocioExcepcion;
import cl.andesrent.excepcion.ValidacionExcepcion;
import cl.andesrent.modelo.Arriendo;
import cl.andesrent.modelo.Bicicleta;
import cl.andesrent.modelo.Carpa;
import cl.andesrent.modelo.Cliente;
import cl.andesrent.modelo.Estado;
import cl.andesrent.modelo.Kayak;
import cl.andesrent.modelo.Temporada;
import cl.andesrent.modelo.TipoBicicleta;
import cl.andesrent.modelo.UsoKayak;
import cl.andesrent.util.Validador;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.util.List;


public class FormularioArriendoController {

    @FunctionalInterface
    public interface Guardador {
        void guardar(Arriendo arriendo)
                throws ValidacionExcepcion, ReglaNegocioExcepcion, PersistenciaExcepcion;
    }

    private static final String CARPA = "Carpa";
    private static final String BICICLETA = "Bicicleta";
    private static final String KAYAK = "Kayak";

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtDias;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private GridPane panelCarpa;
    @FXML private TextField txtCapacidad;
    @FXML private ComboBox<Temporada> cmbTemporada;
    @FXML private GridPane panelBicicleta;
    @FXML private TextField txtAro;
    @FXML private ComboBox<TipoBicicleta> cmbTipoBicicleta;
    @FXML private GridPane panelKayak;
    @FXML private TextField txtRemeros;
    @FXML private ComboBox<UsoKayak> cmbUso;
    @FXML private Label lblError;

    private Guardador guardador;
    private boolean editando = false;
    private Estado estadoActual = Estado.RESERVADO;
    private Arriendo resultado;
    private boolean guardado = false;

    @FXML
    private void initialize() {
        cmbTipo.getItems().addAll(CARPA, BICICLETA, KAYAK);
        cmbTemporada.getItems().addAll(Temporada.values());
        cmbTipoBicicleta.getItems().addAll(TipoBicicleta.values());
        cmbUso.getItems().addAll(UsoKayak.values());

        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> mostrarPanelDelTipo(nuevo));
        cmbTipo.setValue(CARPA);
        txtDias.setText("1");
        lblError.setText("");
    }

    public void setClientes(List<Cliente> clientes) {
        cmbCliente.getItems().setAll(clientes);
    }

    public void setGuardador(Guardador guardador) {
        this.guardador = guardador;
    }

    public void setArriendo(Arriendo arriendo) {
        editando = true;
        estadoActual = arriendo.getEstado();
        lblTitulo.setText("Editar arriendo " + arriendo.getCodigo());

        cmbTipo.setValue(arriendo.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(arriendo.getCodigo());
        txtCodigo.setDisable(true);
        txtMarca.setText(arriendo.getMarca());
        txtModelo.setText(arriendo.getModelo());
        txtDias.setText(String.valueOf(arriendo.getDiasArriendo()));

        for (Cliente c : cmbCliente.getItems()) {
            if (c.getRut().equals(arriendo.getCliente().getRut())) {
                cmbCliente.setValue(c);
                break;
            }
        }

        if (arriendo instanceof Carpa) {
            Carpa carpa = (Carpa) arriendo;
            txtCapacidad.setText(String.valueOf(carpa.getCapacidadPersonas()));
            cmbTemporada.setValue(carpa.getTemporada());
        } else if (arriendo instanceof Bicicleta) {
            Bicicleta bici = (Bicicleta) arriendo;
            txtAro.setText(String.valueOf(bici.getTamanoAro()));
            cmbTipoBicicleta.setValue(bici.getTipoBicicleta());
        } else if (arriendo instanceof Kayak) {
            Kayak kayak = (Kayak) arriendo;
            txtRemeros.setText(String.valueOf(kayak.getCantidadRemeros()));
            cmbUso.setValue(kayak.getUso());
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    public Arriendo getResultado() {
        return resultado;
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            Arriendo arriendo = construirArriendo();
            guardador.guardar(arriendo);
            resultado = arriendo;
            guardado = true;
            cerrar();
        } catch (ValidacionExcepcion e) {
            lblError.setText(e.getMessage());
        } catch (ReglaNegocioExcepcion e) {
            lblError.setText(e.getMessage());
        } catch (PersistenciaExcepcion e) {
            lblError.setText("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void mostrarPanelDelTipo(String tipo) {
        mostrar(panelCarpa, CARPA.equals(tipo));
        mostrar(panelBicicleta, BICICLETA.equals(tipo));
        mostrar(panelKayak, KAYAK.equals(tipo));
        if (!editando && tipo != null && txtCodigo.getText().isEmpty()) {
            txtCodigo.setPromptText("Ej: " + prefijoDe(tipo) + "-0123");
        }
    }

    private void mostrar(GridPane panel, boolean visible) {
        panel.setVisible(visible);
        panel.setManaged(visible);
    }

    private String prefijoDe(String tipo) {
        if (CARPA.equals(tipo)) {
            return Carpa.PREFIJO;
        }
        if (BICICLETA.equals(tipo)) {
            return Bicicleta.PREFIJO;
        }
        return Kayak.PREFIJO;
    }

    private Arriendo construirArriendo() throws ValidacionExcepcion {
        String tipo = cmbTipo.getValue();
        String codigo = Validador.validarCodigo(txtCodigo.getText(), prefijoDe(tipo));
        String marca = Validador.validarTexto("Marca", txtMarca.getText(), 50);
        String modelo = Validador.validarTexto("Modelo", txtModelo.getText(), 50);
        int dias = Validador.parsearEntero("Días de arriendo", txtDias.getText(),
                Arriendo.DIAS_MINIMO, Arriendo.DIAS_MAXIMO);
        Cliente cliente = cmbCliente.getValue();
        if (cliente == null) {
            throw new ValidacionExcepcion("Debe seleccionar un cliente.");
        }
        Estado estado = editando ? estadoActual : Estado.RESERVADO;

        if (CARPA.equals(tipo)) {
            int capacidad = Validador.parsearEntero("Capacidad (personas)", txtCapacidad.getText(),
                    Carpa.CAPACIDAD_MINIMA, Carpa.CAPACIDAD_MAXIMA);
            Temporada temporada = cmbTemporada.getValue();
            if (temporada == null) {
                throw new ValidacionExcepcion("Debe seleccionar la temporada de la carpa.");
            }
            return new Carpa(codigo, marca, modelo, dias, estado, cliente, capacidad, temporada);
        }
        if (BICICLETA.equals(tipo)) {
            int aro = Validador.parsearEntero("Tamaño de aro", txtAro.getText(),
                    Bicicleta.ARO_MINIMO, Bicicleta.ARO_MAXIMO);
            TipoBicicleta tipoBici = cmbTipoBicicleta.getValue();
            if (tipoBici == null) {
                throw new ValidacionExcepcion("Debe seleccionar el tipo de bicicleta.");
            }
            return new Bicicleta(codigo, marca, modelo, dias, estado, cliente, aro, tipoBici);
        }
        int remeros = Validador.parsearEntero("Cantidad de remeros", txtRemeros.getText(),
                Kayak.REMEROS_MINIMO, Kayak.REMEROS_MAXIMO);
        UsoKayak uso = cmbUso.getValue();
        if (uso == null) {
            throw new ValidacionExcepcion("Debe seleccionar el tipo de uso del kayak.");
        }
        return new Kayak(codigo, marca, modelo, dias, estado, cliente, remeros, uso);
    }

    private void cerrar() {
        ((Stage) lblError.getScene().getWindow()).close();
    }
}

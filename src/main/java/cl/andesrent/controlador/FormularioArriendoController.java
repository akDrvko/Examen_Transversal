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

}

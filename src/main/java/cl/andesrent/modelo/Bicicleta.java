package cl.andesrent.modelo;

import cl.andesrent.excepcion.ValidacionException;
import cl.andesrent.util.Validador;

public class Bicicleta extends Arriendo implements ConGarantia{

    public static final String PREFIJO = "BIC";
    public static final int ARO_MINIMO = 20;
    public static final int ARO_MAXIMO = 29;
    private static final int TARIFA_DIARIA = 10000;
    private static final int RECARGO_MONTANA = 3000;
    private static final int GARANTIA = 50000;

    private int tamanoAro;
    private TipoBicicleta tipoBicicleta;

    public Bicicleta(String codigo, String marca, String modelo, int diasArriendo, Estado estado,
                     Cliente cliente, int tamanoAro, TipoBicicleta tipoBicicleta) {
        super(codigo, marca, modelo, diasArriendo, estado, cliente);
        this.tamanoAro = tamanoAro;
        this.tipoBicicleta = tipoBicicleta;
    }

    public int getTamanoAro() {
        return tamanoAro;
    }

    public void setTamanoAro(int tamanoAro) {
        this.tamanoAro = tamanoAro;
    }

    public TipoBicicleta getTipoBicicleta() {
        return tipoBicicleta;
    }

    public void setTipoBicicleta(TipoBicicleta tipoBicicleta) {
        this.tipoBicicleta = tipoBicicleta;
    }

    @Override
    public String getTipo() {
        return "Bicicleta";
    }

    @Override
    public String getPrefijo() {
        return PREFIJO;
    }

    @Override
    public String getDetalle() {
        return "Aro " + tamanoAro + ", " + tipoBicicleta;
    }

    @Override
    public int calcularCostoTotal(int dias) {
        int tarifa = TARIFA_DIARIA;
        if (tipoBicicleta == TipoBicicleta.MONTANA) {
            tarifa += RECARGO_MONTANA;
        }
        return dias * tarifa;
    }

    @Override
    public int calcularGarantia() {
        return GARANTIA;
    }

    @Override
    public void validar() throws ValidacionException {
        super.validar();
        Validador.validarRango("Tamaño de aro", tamanoAro, ARO_MINIMO, ARO_MAXIMO);
        if (tipoBicicleta == null) {
            throw new ValidacionException("Debe seleccionar el tipo de bicicleta.");
        }
    }
}




}

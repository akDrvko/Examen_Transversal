package cl.andesrent.modelo;

import cl.andesrent.excepcion.ValidacionException;
import cl.andesrent.util.Validador;

public class Kayak extends Arriendo implements ConGarantia {

    public static final String PREFIJO = "KAY";
    public static final int REMEROS_MINIMO = 1;
    public static final int REMEROS_MAXIMO = 3;
    private static final int TARIFA_DIARIA_POR_REMERO = 9000;
    private static final int GARANTIA = 80000;

    private int cantidadRemeros;
    private UsoKayak uso;

    public Kayak(String codigo, String marca, String modelo, int diasArriendo, Estado estado,
                 Cliente cliente, int cantidadRemeros, UsoKayak uso) {
        super(codigo, marca, modelo, diasArriendo, estado, cliente);
        this.cantidadRemeros = cantidadRemeros;
        this.uso = uso;
    }

    public int getCantidadRemeros() {
        return cantidadRemeros;
    }

    public void setCantidadRemeros(int cantidadRemeros) {
        this.cantidadRemeros = cantidadRemeros;
    }

    public UsoKayak getUso() {
        return uso;
    }

    public void setUso(UsoKayak uso) {
        this.uso = uso;
    }

    @Override
    public String getTipo() {
        return "Kayak";
    }

    @Override
    public String getPrefijo() {
        return PREFIJO;
    }

    @Override
    public String getDetalle() {
        return cantidadRemeros + (cantidadRemeros == 1 ? " remero, " : " remeros, ") + uso;
    }

    @Override
    public int calcularCostoTotal(int dias) {
        return dias * TARIFA_DIARIA_POR_REMERO * cantidadRemeros;
    }

    @Override
    public int calcularGarantia() {
        return GARANTIA;
    }

    @Override
    public void validar() throws ValidacionException {
        super.validar();
        Validador.validarRango("Cantidad de remeros", cantidadRemeros,
                REMEROS_MINIMO, REMEROS_MAXIMO);
        if (uso == null) {
            throw new ValidacionException("Debe seleccionar el tipo de uso del kayak.");
        }
    }
}

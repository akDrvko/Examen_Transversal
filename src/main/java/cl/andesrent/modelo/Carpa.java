package cl.andesrent.modelo;

import cl.andesrent.excepcion.ValidacionException;
import cl.andesrent.util.Validador;

public class Carpa extends Arriendo{

    public static final String PREFIJO = "CAR";
    public static final int CAPACIDAD_MINIMA = 1;
    public static final int CAPACIDAD_MAXIMA = 8;
    private static final int TARIFA_DIARIA = 6000;
    private static final int RECARGO_INVIERNO = 2000;

    private int capacidadPersonas;
    private Temporada temporada;

    public Carpa(String codigo, String marca, String modelo, int diasArriendo, Estado estado,
                 Cliente cliente, int capacidadPersonas, Temporada temporada) {
        super(codigo, marca, modelo, diasArriendo, estado, cliente);
        this.capacidadPersonas = capacidadPersonas;
        this.temporada = temporada;
    }

    public int getCapacidadPersonas() {
        return capacidadPersonas;
    }

    public void setCapacidadPersonas(int capacidadPersonas) {
        this.capacidadPersonas = capacidadPersonas;
    }

    public Temporada getTemporada() {
        return temporada;
    }

    public void setTemporada(Temporada temporada) {
        this.temporada = temporada;
    }

    @Override
    public String getTipo() {
        return "Carpa";
    }

    @Override
    public String getPrefijo() {
        return PREFIJO;
    }

    @Override
    public String getDetalle() {
        return capacidadPersonas + " personas, " + temporada;
    }

    @Override
    public int calcularCostoTotal(int dias) {
        int tarifa = TARIFA_DIARIA;
        if (temporada == Temporada.INVIERNO) {
            tarifa += RECARGO_INVIERNO;
        }
        return dias * tarifa;
    }

    @Override
    public void validar() throws ValidacionException {
        super.validar();
        Validador.validarRango("Capacidad de personas", capacidadPersonas,
                CAPACIDAD_MINIMA, CAPACIDAD_MAXIMA);
        if (temporada == null) {
            throw new ValidacionException("Debe seleccionar la temporada de la carpa.");
        }
    }
}

}

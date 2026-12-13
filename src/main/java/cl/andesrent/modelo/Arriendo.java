package cl.andesrent.modelo;

import cl.andesrent.modelo.excepcion.ValidacionException;
import cl.andesrent.modelo.util.Validador;

public abstract class Arriendo {

    public static final int DIAS_MINIMO = 1;
    public static final int DIAS_MAXIMO = 30;

    private final String codigo;
    private String marca;
    private String modelo;
    private int diasArriendo;
    private Estado estado;
    private Cliente cliente;

    protected Arriendo(String codigo, String marca, String modelo, int diasArriendo,
                       Estado estado, Cliente cliente) {
        this.codigo = codigo;
        this.marca = marca;
        this.modelo = modelo;
        this.diasArriendo = diasArriendo;
        this.estado = estado;
        this.cliente = cliente;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getDiasArriendo() {
        return diasArriendo;
    }

    public void setDiasArriendo(int diasArriendo) {
        this.diasArriendo = diasArriendo;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public abstract String getTipo();

    public abstract String getPrefijo();

    public abstract String getDetalle();

    public abstract int calcularCostoTotal(int dias);

    public int calcularCostoTotal() {
        return calcularCostoTotal(diasArriendo);
    }

    public boolean estaActivo() {
        return estado != Estado.DEVUELTO;
    }

    public void validar() throws ValidacionException {
        Validador.validarCodigo(codigo, getPrefijo());
        Validador.validarTexto("Marca", marca, 50);
        Validador.validarTexto("Modelo", modelo, 50);
        Validador.validarRango("Días de arriendo", diasArriendo, DIAS_MINIMO, DIAS_MAXIMO);
        if (cliente == null) {
            throw new ValidacionException("El arriendo debe estar asociado a un cliente.");
        }
        if (estado == null) {
            throw new ValidacionException("El arriendo debe tener un estado.");
        }
    }

    @Override
    public String toString() {
        return getTipo() + " " + codigo + " (" + marca + " " + modelo + ")";
    }
}

}

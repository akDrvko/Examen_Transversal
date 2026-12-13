package cl.andesrent.excepcion;

public class ValidacionExcepcion extends Exception{

    private static final long serialVersionUID = 1L;

    public ValidacionExcepcion(String mensaje) {
        super(mensaje);
    }

    public ValidacionExcepcion(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

package cl.andesrent.excepcion;

public class ReglaNegocioExcepcion extends Exception{

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }

    public ReglaNegocioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

package cl.andesrent.excepcion;

public class ReglaNegocioExcepcion extends Exception{

    public ReglaNegocioExcepcion(String mensaje) {
        super(mensaje);
    }

    public ReglaNegocioExcepcion(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

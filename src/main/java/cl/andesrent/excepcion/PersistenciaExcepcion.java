package cl.andesrent.excepcion;

public class PersistenciaExcepcion extends Exception{
    private static final long serialVersionUID = 1L;

    public PersistenciaExcepcion(String mensaje) {
        super(mensaje);
    }

    public PersistenciaExcepcion(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
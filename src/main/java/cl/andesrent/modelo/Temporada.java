package cl.andesrent.modelo;

public enum Temporada {
    VERANO("Verano"),
    TRES_ESTACIONES("Tres estaciones"),
    INVIERNO("Invierno");

    private final String etiqueta;

    Temporada(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static Temporada desdeEtiqueta(String etiqueta) {
        for (Temporada valor : values()) {
            if (valor.etiqueta.equals(etiqueta)) {
                return valor;
            }
        }
        throw new IllegalArgumentException("Valor desconocido para Temporada: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}

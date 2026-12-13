package cl.andesrent.modelo;

public enum TipoBicicleta {
    MONTANA("Montaña"),
    RUTA("Ruta"),
    URBANA("Urbana");

    private final String etiqueta;

    TipoBicicleta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static TipoBicicleta desdeEtiqueta(String etiqueta) {
        for (TipoBicicleta valor : values()) {
            if (valor.etiqueta.equals(etiqueta)) {
                return valor;
            }
        }
        throw new IllegalArgumentException("Valor desconocido para TipoBicicleta: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}

package cl.andesrent.modelo;

public enum UsoKayak {
    RIO("Rio"),
    LAGO("Lago"),
    MAR("Mar");

    private final String etiqueta;

    UsoKayak(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static UsoKayak desdeEtiqueta(String etiqueta) {
        for (UsoKayak valor : values()) {
            if (valor.etiqueta.equals(etiqueta)) {
                return valor;
            }
        }
        throw new IllegalArgumentException("Valor desconocido para UsoKayak: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}

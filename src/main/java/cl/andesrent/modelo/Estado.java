package cl.andesrent.modelo;

public enum Estado {
    RESERVADO("Reservado"),
    EN_USO("En uso"),
    DEVUELTO("Devuelto");

    private final String etiqueta;

    Estado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean esFinal() {
        return this == DEVUELTO;
    }

    public Estado siguiente() {
        switch (this) {
            case RESERVADO:
                return EN_USO;
            case EN_USO:
                return DEVUELTO;
            default:
                return this;
        }
    }

    public static Estado desdeEtiqueta(String etiqueta) {
        for (Estado e : values()) {
            if (e.etiqueta.equals(etiqueta)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado desconocido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}

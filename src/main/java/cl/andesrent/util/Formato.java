package cl.andesrent.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public final class Formato {

    private static final DecimalFormat FORMATO_PESOS;

    static {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        FORMATO_PESOS = new DecimalFormat("#,##0", simbolos);
    }

    private Formato() {
    }

    public static String pesos(int monto) {
        return "$" + FORMATO_PESOS.format(monto);
    }
}

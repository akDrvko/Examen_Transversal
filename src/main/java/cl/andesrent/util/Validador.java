package cl.andesrent.util;

import cl.andesrent.excepcion.ValidacionException;

import java.util.regex.Pattern;

public final class Validador {

    private static final Pattern PATRON_TELEFONO = Pattern.compile("^[0-9]{9}$");
    private static final Pattern PATRON_CODIGO = Pattern.compile("^(CAR|BIC|KAY)-[0-9]{4}$");
    private static final Pattern PATRON_NOMBRE =
            Pattern.compile("^\\p{L}+(?:[ '\\-]+\\p{L}+)+$");
    private static final Pattern PATRON_CUERPO_RUT = Pattern.compile("^[0-9]{7,8}$");

    private Validador() {
    }

    public static String validarRut(String texto) throws ValidacionException {
        String limpio = texto == null ? "" : texto.replace(".", "").replace("-", "")
                .replace(" ", "").toUpperCase();
        if (limpio.length() < 2) {
            throw new ValidacionException("El RUT es obligatorio (ejemplo: 12.345.678-5).");
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char digito = limpio.charAt(limpio.length() - 1);
        if (!PATRON_CUERPO_RUT.matcher(cuerpo).matches()) {
            throw new ValidacionException("El RUT debe tener 7 u 8 dígitos antes del dígito verificador.");
        }
        if (digito != calcularDigitoVerificador(cuerpo)) {
            throw new ValidacionException("El dígito verificador del RUT no es válido.");
        }
        return cuerpo + "-" + digito;
    }

    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }

    public static String validarNombre(String texto) throws ValidacionException {
        String limpio = texto == null ? "" : texto.trim().replaceAll("\\s+", " ");
        if (limpio.isEmpty()) {
            throw new ValidacionException("El nombre completo es obligatorio.");
        }
        if (limpio.length() > 100) {
            throw new ValidacionException("El nombre completo no puede superar los 100 caracteres.");
        }
        if (!PATRON_NOMBRE.matcher(limpio).matches()) {
            throw new ValidacionException(
                    "Ingrese nombre y apellido usando solo letras (sin números ni símbolos).");
        }
        return limpio;
    }

    public static String validarTelefono(String texto) throws ValidacionException {
        String limpio = texto == null ? "" : texto.trim();
        if (limpio.isEmpty()) {
            throw new ValidacionException("El teléfono es obligatorio.");
        }
        if (!PATRON_TELEFONO.matcher(limpio).matches()) {
            throw new ValidacionException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }
        return limpio;
    }

    public static String validarCodigo(String texto, String prefijoEsperado)
            throws ValidacionException {
        String limpio = texto == null ? "" : texto.trim().toUpperCase();
        if (limpio.isEmpty()) {
            throw new ValidacionException("El código es obligatorio (ejemplo: " + prefijoEsperado + "-0123).");
        }
        if (!PATRON_CODIGO.matcher(limpio).matches()) {
            throw new ValidacionException(
                    "El código debe ser un prefijo (CAR, BIC o KAY), un guion y cuatro dígitos. "
                            + "Ejemplo: " + prefijoEsperado + "-0123.");
        }
        if (!limpio.startsWith(prefijoEsperado + "-")) {
            throw new ValidacionException("El prefijo del código debe ser " + prefijoEsperado
                    + " para este tipo de equipo.");
        }
        return limpio;
    }

    public static String validarTexto(String campo, String texto, int largoMaximo)
            throws ValidacionException {
        String limpio = texto == null ? "" : texto.trim();
        if (limpio.isEmpty()) {
            throw new ValidacionException("El campo \"" + campo + "\" es obligatorio.");
        }
        if (limpio.length() > largoMaximo) {
            throw new ValidacionException("El campo \"" + campo + "\" no puede superar los "
                    + largoMaximo + " caracteres.");
        }
        return limpio;
    }

    public static int parsearEntero(String campo, String texto, int minimo, int maximo)
            throws ValidacionException {
        String limpio = texto == null ? "" : texto.trim();
        if (limpio.isEmpty()) {
            throw new ValidacionException("El campo \"" + campo + "\" es obligatorio.");
        }
        int valor;
        try {
            valor = Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo \"" + campo + "\" debe ser un número entero.", e);
        }
        validarRango(campo, valor, minimo, maximo);
        return valor;
    }

    public static void validarRango(String campo, int valor, int minimo, int maximo)
            throws ValidacionException {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException("El campo \"" + campo + "\" debe estar entre "
                    + minimo + " y " + maximo + ".");
        }
    }
}

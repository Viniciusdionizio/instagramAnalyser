package modelo;

import java.util.Locale;
import java.util.regex.Pattern;

public final class Username {
    private static final Pattern VALIDO = Pattern.compile("[A-Za-z0-9._]{1,30}");

    private Username() {
    }

    public static String normalizar(String bruto) {
        if (bruto == null) {
            return null;
        }
        String valor = limpar(bruto);
        if (!VALIDO.matcher(valor).matches()) {
            return null;
        }
        return valor.toLowerCase(Locale.ROOT);
    }

    public static String exibicao(String bruto) {
        return bruto == null ? "" : limpar(bruto);
    }

    private static String limpar(String bruto) {
        String valor = bruto.trim();
        while (valor.startsWith("@")) {
            valor = valor.substring(1).trim();
        }
        return valor;
    }
}

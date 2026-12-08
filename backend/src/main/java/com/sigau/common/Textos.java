package com.sigau.common;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class Textos {

    private static final Locale ES = Locale.forLanguageTag("es-AR");

    // Abreviaturas habituales en nombres de calles. Se escriben siempre igual
    // para que "av rivadavia", "Avda. Rivadavia" y "AV. RIVADAVIA" sean la
    // misma calle.
    private static final Map<String, String> ABREVIATURAS = Map.ofEntries(
            Map.entry("av", "Av."),
            Map.entry("avda", "Av."),
            Map.entry("avenida", "Av."),
            Map.entry("gral", "Gral."),
            Map.entry("cnel", "Cnel."),
            Map.entry("tte", "Tte."),
            Map.entry("dr", "Dr."),
            Map.entry("pje", "Pje."),
            Map.entry("pasaje", "Pje."),
            Map.entry("pres", "Pres."),
            Map.entry("pte", "Pres."),
            Map.entry("sta", "Sta."),
            Map.entry("sto", "Sto."),
            Map.entry("ing", "Ing."),
            Map.entry("cmte", "Cmte."),
            Map.entry("int", "Int."));

    private static final Set<String> MINUSCULAS =
            Set.of("de", "del", "la", "las", "los", "el", "y", "e");

    private Textos() {
    }

    public static String limpiar(String valor) {
        if (valor == null) {
            return null;
        }

        String resultado = valor.trim().replaceAll("\\s+", " ");

        return resultado.isEmpty() ? null : resultado;
    }

    // Clave para comparar textos sin importar mayúsculas, tildes ni espacios.
    public static String clave(String valor) {
        String limpio = limpiar(valor);

        if (limpio == null) {
            return "";
        }

        return Normalizer.normalize(limpio, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace(".", "")
                .toLowerCase(ES);
    }

    // Primera letra en mayúscula y el resto en minúscula: "FRESNO americano"
    // queda "Fresno americano".
    public static String oracion(String valor) {
        String limpio = limpiar(valor);

        if (limpio == null) {
            return null;
        }

        String minusculas = limpio.toLowerCase(ES);

        return minusculas.substring(0, 1).toUpperCase(ES) + minusculas.substring(1);
    }

    public static String nombreDeCalle(String valor) {
        String limpio = limpiar(valor);

        if (limpio == null) {
            return null;
        }

        // Puntos y comas pegados o con espacios de más: "Av.Rivadavia" o "Av . Rivadavia"
        limpio = limpio
                .replaceAll("\\s+([.,])", "$1")
                .replaceAll("([.,])(?=\\S)", "$1 ")
                .replaceAll("\\s+", " ")
                .trim();

        String[] palabras = limpio.split(" ");
        StringBuilder resultado = new StringBuilder();

        for (int i = 0; i < palabras.length; i++) {
            String palabra = palabras[i];
            String base = palabra.replace(".", "").toLowerCase(ES);

            String formateada;

            if (ABREVIATURAS.containsKey(base)) {
                formateada = ABREVIATURAS.get(base);
            } else if (i > 0 && MINUSCULAS.contains(base)) {
                formateada = base;
            } else if (palabra.matches("(?i)[ivx]{2,}")) {
                // Números romanos: "Pio XII", "Juan XXIII"
                formateada = palabra.toUpperCase(ES);
            } else {
                String minusculas = palabra.toLowerCase(ES);
                formateada = minusculas.substring(0, 1).toUpperCase(ES)
                        + minusculas.substring(1);
            }

            if (resultado.length() > 0) {
                resultado.append(' ');
            }

            resultado.append(formateada);
        }

        return resultado.toString();
    }
}

package com.tecsup.restaurante.menu.util;

public class StringUtils {

    /**
     * Capitaliza la primera letra de cada palabra
     */
    public static String capitalizarPalabras(String texto) {
        if (texto == null || texto.isEmpty()) {
            return texto;
        }

        String[] palabras = texto.toLowerCase().split("\\s+");
        StringBuilder resultado = new StringBuilder();

        for (String palabra : palabras) {
            if (!palabra.isEmpty()) {
                resultado.append(Character.toUpperCase(palabra.charAt(0)))
                        .append(palabra.substring(1))
                        .append(" ");
            }
        }

        return resultado.toString().trim();
    }

    /**
     * Limpia espacios extras de un string
     */
    public static String limpiarEspacios(String texto) {
        if (texto == null) {
            return null;
        }
        return texto.trim().replaceAll("\\s+", " ");
    }

    /**
     * Convierte a slug (url-friendly)
     */
    public static String convertirASlug(String texto) {
        if (texto == null || texto.isEmpty()) {
            return "";
        }

        return texto.toLowerCase()
                .replaceAll("[áàäâ]", "a")
                .replaceAll("[éèëê]", "e")
                .replaceAll("[íìïî]", "i")
                .replaceAll("[óòöô]", "o")
                .replaceAll("[úùüû]", "u")
                .replaceAll("[ñ]", "n")
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }

    /**
     * Trunca un string a una longitud máxima
     */
    public static String truncar(String texto, int longitudMaxima) {
        if (texto == null || texto.length() <= longitudMaxima) {
            return texto;
        }
        return texto.substring(0, longitudMaxima) + "...";
    }

    /**
     * Verifica si un string está vacío o es nulo
     */
    public static boolean esVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    /**
     * Verifica si un string NO está vacío
     */
    public static boolean noEsVacio(String texto) {
        return !esVacio(texto);
    }

    /**
     * Elimina caracteres especiales
     */
    public static String eliminarCaracteresEspeciales(String texto) {
        if (texto == null) {
            return null;
        }
        return texto.replaceAll("[^a-zA-Z0-9\\s]", "");
    }
}
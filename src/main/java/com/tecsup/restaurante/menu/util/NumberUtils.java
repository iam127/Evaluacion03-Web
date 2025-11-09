package com.tecsup.restaurante.menu.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

public class NumberUtils {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.00");
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("S/ #,##0.00");

    /**
     * Redondea un BigDecimal a 2 decimales
     */
    public static BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Redondea un BigDecimal a n decimales
     */
    public static BigDecimal redondear(BigDecimal valor, int decimales) {
        return valor.setScale(decimales, RoundingMode.HALF_UP);
    }

    /**
     * Formatea un número a string con separador de miles
     */
    public static String formatearNumero(BigDecimal valor) {
        return DECIMAL_FORMAT.format(valor);
    }

    /**
     * Formatea un número como moneda (Soles peruanos)
     */
    public static String formatearMoneda(BigDecimal valor) {
        return CURRENCY_FORMAT.format(valor);
    }

    /**
     * Calcula el porcentaje de un valor
     */
    public static BigDecimal calcularPorcentaje(BigDecimal valor, BigDecimal porcentaje) {
        return valor.multiply(porcentaje).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    /**
     * Suma una lista de BigDecimal
     */
    public static BigDecimal sumar(BigDecimal... valores) {
        BigDecimal suma = BigDecimal.ZERO;
        for (BigDecimal valor : valores) {
            if (valor != null) {
                suma = suma.add(valor);
            }
        }
        return suma;
    }

    /**
     * Verifica si un número es cero
     */
    public static boolean esCero(BigDecimal valor) {
        return valor.compareTo(BigDecimal.ZERO) == 0;
    }

    /**
     * Verifica si un número es positivo
     */
    public static boolean esPositivo(BigDecimal valor) {
        return valor.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Verifica si un número es negativo
     */
    public static boolean esNegativo(BigDecimal valor) {
        return valor.compareTo(BigDecimal.ZERO) < 0;
    }
}
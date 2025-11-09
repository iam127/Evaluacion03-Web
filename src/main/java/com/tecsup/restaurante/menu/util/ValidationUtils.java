package com.tecsup.restaurante.menu.util;

import com.tecsup.restaurante.menu.exception.BusinessException;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public class ValidationUtils {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9]{9}$");

    /**
     * Valida que un string no sea nulo ni vacío
     */
    public static void validarStringNoVacio(String valor, String nombreCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new BusinessException("El campo " + nombreCampo + " no puede estar vacío");
        }
    }

    /**
     * Valida que un número sea positivo
     */
    public static void validarNumeroPositivo(BigDecimal valor, String nombreCampo) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El campo " + nombreCampo + " debe ser mayor a cero");
        }
    }

    /**
     * Valida que un número no sea negativo
     */
    public static void validarNumeroNoNegativo(BigDecimal valor, String nombreCampo) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("El campo " + nombreCampo + " no puede ser negativo");
        }
    }

    /**
     * Valida formato de email
     */
    public static void validarEmail(String email) {
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new BusinessException("El formato del email es inválido");
        }
    }

    /**
     * Valida formato de teléfono peruano (9 dígitos)
     */
    public static void validarTelefono(String telefono) {
        if (telefono == null || !PHONE_PATTERN.matcher(telefono).matches()) {
            throw new BusinessException("El teléfono debe tener 9 dígitos");
        }
    }

    /**
     * Valida rango de valores
     */
    public static void validarRango(BigDecimal valor, BigDecimal min, BigDecimal max, String nombreCampo) {
        if (valor.compareTo(min) < 0 || valor.compareTo(max) > 0) {
            throw new BusinessException(
                    String.format("El campo %s debe estar entre %s y %s", nombreCampo, min, max)
            );
        }
    }

    /**
     * Valida que un ID no sea nulo ni menor a 1
     */
    public static void validarId(Long id, String nombreEntidad) {
        if (id == null || id < 1) {
            throw new BusinessException("El ID de " + nombreEntidad + " es inválido");
        }
    }
}
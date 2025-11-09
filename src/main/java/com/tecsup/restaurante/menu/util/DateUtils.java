package com.tecsup.restaurante.menu.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class DateUtils {

    private static final DateTimeFormatter FORMATTER_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATTER_DATETIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    /**
     * Formatea una fecha a string
     */
    public static String formatearFecha(LocalDate fecha) {
        return fecha != null ? fecha.format(FORMATTER_DATE) : null;
    }

    /**
     * Formatea una fecha-hora a string
     */
    public static String formatearFechaHora(LocalDateTime fechaHora) {
        return fechaHora != null ? fechaHora.format(FORMATTER_DATETIME) : null;
    }

    /**
     * Obtiene la fecha actual
     */
    public static LocalDate obtenerFechaActual() {
        return LocalDate.now();
    }

    /**
     * Obtiene la fecha-hora actual
     */
    public static LocalDateTime obtenerFechaHoraActual() {
        return LocalDateTime.now();
    }

    /**
     * Calcula días entre dos fechas
     */
    public static long calcularDiasEntre(LocalDate fechaInicio, LocalDate fechaFin) {
        return ChronoUnit.DAYS.between(fechaInicio, fechaFin);
    }

    /**
     * Verifica si una fecha es pasada
     */
    public static boolean esFechaPasada(LocalDate fecha) {
        return fecha.isBefore(LocalDate.now());
    }

    /**
     * Verifica si una fecha es futura
     */
    public static boolean esFechaFutura(LocalDate fecha) {
        return fecha.isAfter(LocalDate.now());
    }

    /**
     * Agrega días a una fecha
     */
    public static LocalDate agregarDias(LocalDate fecha, long dias) {
        return fecha.plusDays(dias);
    }

    /**
     * Resta días a una fecha
     */
    public static LocalDate restarDias(LocalDate fecha, long dias) {
        return fecha.minusDays(dias);
    }
}
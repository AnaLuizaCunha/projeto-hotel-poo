package com.analuizacunha.projeto.util;

import com.analuizacunha.projeto.exception.DataInvalidaException;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class Util {
    private static final Locale locale = Locale.of("pt", "BR");
    private static final NumberFormat formatador = NumberFormat.getNumberInstance(locale);
    private static final NumberFormat formatadorMoeda = NumberFormat.getCurrencyInstance(locale);
    private final static DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    static {
        formatador.setMaximumFractionDigits(2);
        formatador.setMinimumFractionDigits(2);
        formatadorMoeda.setMaximumFractionDigits(2);
        formatadorMoeda.setMinimumFractionDigits(2);
    }

    public static String formatarNumero(double valor) {
        return formatador.format(valor);
    }

    public static String formatarMoeda(double valor) {
        return formatadorMoeda.format(valor);
    }

    public static LocalDateTime strToLocalDateTime(String umaDataHora) {
        try {
            return LocalDateTime.parse(umaDataHora, dateTimeFormatter);
        } catch (DateTimeParseException e) {
            throw new DataInvalidaException(
                "Data e hora inválidas. Use o formato DD/MM/AAAA HH:MM:SS.");
        }
    }

    public static String localDateTimeToStr(LocalDateTime localDateTime) {
        if (localDateTime == null)
            return "-";
        return localDateTime.format(dateTimeFormatter);
    }
}

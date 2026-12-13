package com.beta.expedition.android.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class FormatUtils {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DecimalFormat MONEY_FMT;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("ru", "RU"));
        symbols.setGroupingSeparator(' ');
        MONEY_FMT = new DecimalFormat("#,##0.##", symbols);
    }

    private FormatUtils() {
    }

    public static String date(LocalDate date) {
        return date == null ? "—" : DATE_FMT.format(date);
    }

    public static String isoDate(LocalDate date) {
        return date == null ? "" : date.toString();
    }

    public static String dateTime(OffsetDateTime dt) {
        if (dt == null) {
            return "—";
        }
        return DATE_TIME_FMT.format(dt.atZoneSameInstant(ZoneId.systemDefault()));
    }

    public static String decimal(BigDecimal value) {
        return value == null ? "—" : MONEY_FMT.format(value);
    }

    public static String stars(int score) {
        int clamped = Math.max(0, Math.min(5, score));
        return "★".repeat(clamped) + "☆".repeat(5 - clamped);
    }

    public static String nonBlankOrDash(String text) {
        return (text == null || text.isBlank()) ? "—" : text;
    }
}

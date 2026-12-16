package com.africalink.social.util;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formateur de dates en français pour le fil, le profil et les événements.
 */
public final class DateFormatUtil {

    private static final String[] SHORT_MONTHS = {
            "JAN", "FÉV", "MAR", "AVR", "MAI", "JUIN",
            "JUIL", "AOÛT", "SEP", "OCT", "NOV", "DÉC"
    };

    private static final DateTimeFormatter SHORT_DATE =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.FRENCH);

    private DateFormatUtil() {
    }

    public static String formatRelative(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "à l'instant";
        }
        LocalDateTime now = LocalDateTime.now();
        if (dateTime.isAfter(now)) {
            return dateTime.format(SHORT_DATE);
        }
        Duration diff = Duration.between(dateTime, now);
        long minutes = diff.toMinutes();
        if (minutes < 1) {
            return "à l'instant";
        }
        if (minutes < 60) {
            return "il y a " + minutes + " min";
        }
        long hours = diff.toHours();
        if (hours < 24) {
            return "il y a " + hours + " h";
        }
        long days = diff.toDays();
        if (days == 1) {
            return "hier";
        }
        if (days < 30) {
            return "il y a " + days + " j";
        }
        return dateTime.format(SHORT_DATE);
    }

    public static String formatDay(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "--";
        }
        return String.format("%02d", dateTime.getDayOfMonth());
    }

    public static String formatMonthShort(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "---";
        }
        return SHORT_MONTHS[dateTime.getMonthValue() - 1];
    }

    public static String formatHour(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        return String.format("%02d h %02d", dateTime.getHour(), dateTime.getMinute());
    }
}

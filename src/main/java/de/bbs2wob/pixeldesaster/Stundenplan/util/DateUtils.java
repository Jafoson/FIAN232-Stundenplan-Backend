package de.bbs2wob.pixeldesaster.Stundenplan.util;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

public class DateUtils {

    // Konvertiert einen Datumsstring im Format dd.MM.yyyy in ein java.util.Date
    public static Date parseToDate(String dateString) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.GERMANY);
        try {
            return dateFormat.parse(dateString);
        } catch (Exception e) {
            throw new IllegalArgumentException("Ungültiges Datumsformat: " + dateString, e);
        }
    }

    // Konvertiert einen Datumsstring im Format dd.MM.yyyy in ein java.time.LocalDate
    public static LocalDate parseToLocalDate(String dateString) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        try {
            return LocalDate.parse(dateString, formatter);
        } catch (Exception e) {
            throw new IllegalArgumentException("Ungültiges Datumsformat: " + dateString, e);
        }
    }

    // Optional: Umwandlung von java.util.Date zu java.time.LocalDate
    public static LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
    }

    // Optional: Umwandlung von java.time.LocalDate zu java.util.Date
    public static Date toDate(LocalDate localDate) {
        return java.util.Date.from(localDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
    }
}

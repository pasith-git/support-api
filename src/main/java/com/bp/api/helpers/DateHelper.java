package com.bp.api.helpers;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateHelper {
    public static final String DATE_TIME = "dd/MM/yyyy HH:mm";
    public static final String DATE = "dd/MM/yyyy";
    public static final String TIME = "HH:mm";

    public static final String LA_DATE_TIME = "dd/MM/yyyy HH:mm";
    public static final String LA_DATE = "dd/MM/yyyy";

    public static LocalDateTime convertTimestampToLocalDateTime(Timestamp timestamp) {
        return timestamp != null ? timestamp.toLocalDateTime() : null;
    }

    // Convert String to LocalDateTime
    public static LocalDateTime convertStringToLocalDateTime(String dateTimeString, String format) {
        if (dateTimeString == null || dateTimeString.isEmpty()) {
            return null;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        try {
            return LocalDateTime.parse(dateTimeString, formatter);
        } catch (DateTimeParseException e) {
            throw new DateTimeParseException("Failed to parse date: " + dateTimeString, dateTimeString,
                    e.getErrorIndex(), e);
        }
    }

    public static String convertLocalDateTimeToString(LocalDateTime dateTime, String format) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        String formattedDateTime = dateTime.format(formatter);
        return formattedDateTime;
    }
}

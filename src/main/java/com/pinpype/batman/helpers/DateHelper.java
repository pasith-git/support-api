package com.pinpype.batman.helpers;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateHelper {
    public static final String DATE_TIME = "yyyy-MM-dd HH:mm";
    public static final String DATE = "yyyy-MM-dd";
    public static final String TIME = "HH:mm";

    public static OffsetDateTime convertTimestampToOffsetDateTime(Timestamp timestamp) {
        return timestamp != null ? timestamp.toInstant().atOffset(OffsetDateTime.now().getOffset()) : null;
    }

    public OffsetDateTime convertStringToOffsetDateTime(String dateTimeString, String format) {
        if (dateTimeString == null || dateTimeString.isEmpty()) {
            return null;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format + " XXX");
        try {
            return OffsetDateTime.parse(dateTimeString + " +00:00", formatter);
        } catch (DateTimeParseException e) {
            throw new DateTimeParseException("Failed to parse date: " + dateTimeString, dateTimeString, e.getErrorIndex(), e);
        }
    }
}

package com.pinpype.batman.helpers;

import java.sql.Timestamp;
import java.time.OffsetDateTime;

public class DateHelper {
    public static final String DATE_TIME = "yyyy-MM-dd HH:mm";
    public static final String DATE = "yyyy-MM-dd";
    public static final String TIME = "HH:mm";

    public static OffsetDateTime convertToOffsetDateTime(Timestamp timestamp) {
        return timestamp != null ? timestamp.toInstant().atOffset(OffsetDateTime.now().getOffset()) : null;
    }
}

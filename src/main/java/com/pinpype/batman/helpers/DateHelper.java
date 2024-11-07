package com.pinpype.batman.helpers;

import java.sql.Timestamp;
import java.time.OffsetDateTime;

public class DateHelper {
   public static OffsetDateTime convertToOffsetDateTime(Timestamp timestamp) {
        return timestamp != null ? timestamp.toInstant().atOffset(OffsetDateTime.now().getOffset()) : null;
    } 
}

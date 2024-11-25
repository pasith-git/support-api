package com.pinpype.batman.helpers.generator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class WalletGenerator {
    public static String generateRefNumber() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(dtf);

        String uuidPart = UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        return timestamp + "-" + uuidPart;
    }
}

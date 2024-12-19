package com.pinpype.batman.helpers.generator;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

public class RefGenerator {

    private static final String PREFIX = "Pinpype";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int RANDOM_STRING_LENGTH = 6;
    private static final AtomicInteger COUNTER = new AtomicInteger(1);
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generateOrderRef(Integer orderNumber) {
        return PREFIX + "-" + DATE_TIME_FORMATTER.format(LocalDateTime.now()) + "-" + generateShortRandomString() + "-"
                + String.format("%03d", orderNumber);
    }

    public static String generateShortRandomString() {
        StringBuilder randomString = new StringBuilder();
        for (int i = 0; i < RANDOM_STRING_LENGTH; i++) {
            randomString.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
        }

        // Add a formatted number
        String number = String.format("%04d", COUNTER.getAndIncrement());

        // Combine random string and number
        return randomString.toString() + number;
    }
}

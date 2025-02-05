package com.bp.billWeb.helpers;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

public class StringHelper {
    public static String maskAfterUnderscore(String input) {
        if (input == null || !input.contains("_")) {
            return input;
        }
        return input.replaceAll("_(.*)", "_****************");
    }

    public static String replaceQuestionMarks(String input, List<Object> replacements) {
        StringBuilder result = new StringBuilder();
        int replacementIndex = 0;

        for (char c : input.toCharArray()) {
            if (c == '?' && replacementIndex < replacements.size()) {
                result.append(replacements.get(replacementIndex++));
            } else {
                result.append(c);
            }
        }

        if (replacementIndex < replacements.size()) {
            throw new IllegalArgumentException("Too many replacements for the number of question marks.");
        }

        return result.toString();
    }

    public static String encodeBase64(String input) {
        return Base64.getEncoder().encodeToString(input.getBytes(StandardCharsets.UTF_8));
    }
}

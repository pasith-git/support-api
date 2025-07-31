package com.bp.api.helpers;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StringHelper {

    public static String generatePlaceholders(String _char, int count) {
        return String.join(", ", java.util.Collections.nCopies(count, _char));
    }

    public static String toQueryString(Map<String, Object> params) {
        return params.entrySet().stream()
                .map(entry -> {
                    try {
                        return URLEncoder.encode(entry.getKey(), "UTF-8") + "=" +
                                URLEncoder.encode(String.valueOf(entry.getValue()), "UTF-8");
                    } catch (UnsupportedEncodingException e) {
                        throw new RuntimeException(e);
                    }
                })
                .collect(Collectors.joining("&"));
    }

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

    public static String[] splitStringIntoFourPartitions(String input) {
        int length = input.length();
        int partitionSize = length / 4;

        String[] partitions = new String[4];

        for (int i = 0; i < 3; i++) {
            partitions[i] = input.substring(i * partitionSize, (i + 1) * partitionSize);
        }

        partitions[3] = input.substring(3 * partitionSize);

        return partitions;
    }
}

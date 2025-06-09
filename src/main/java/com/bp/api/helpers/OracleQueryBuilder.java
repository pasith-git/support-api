package com.bp.api.helpers;

import java.util.Arrays;

public class OracleQueryBuilder {

    public static String getColumns(String prefix, String... columns) {
        return String.join(", ",
                Arrays.stream(columns).map(value -> {
                    String resultPrefix = !prefix.isBlank() ? prefix + "." : prefix;
                    return String.format("%s%s", resultPrefix, value);
                })
                        .collect(java.util.stream.Collectors.toList()));

    }

}
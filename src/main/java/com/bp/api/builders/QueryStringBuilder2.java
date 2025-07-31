package com.bp.api.builders;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

@Component
public class QueryStringBuilder2 {

    public String getColumns(String prefix, String... columns) {
        return String.join(", ",
                Arrays.stream(columns).map(value -> {
                    String column = !prefix.isBlank() ? "'" + value + "', " : "";
                    String resultPrefix = !prefix.isBlank() ? prefix + "." : prefix;
                    return String.format("%s%s%s", column, resultPrefix, value);
                })
                        .collect(java.util.stream.Collectors.toList()));

    }

    public String[] includeOrExcludeColumns(String[] columns, String prefix, Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields) {
        return List
                .of(columns)
                .stream()
                .filter(column -> {
                    if (includeFields.isPresent() && includeFields.get().size() > 0) {
                        return includeFields.get().contains((!prefix.isBlank() ? prefix + "." : "") + column);
                    } else {
                        if (excludeFields.isPresent() && excludeFields.get().size() > 0) {
                            return !excludeFields.get().contains((!prefix.isBlank() ? prefix + "." : "") + column);
                        } else {
                            return true;
                        }
                    }

                })
                .toArray(String[]::new);
    }

    public Boolean existColumn(String column, Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields) {
        return excludeFields.isPresent()
                ? !excludeFields.get().contains(column)
                : includeFields.isPresent() ? includeFields.get().contains(column) : true;
    }

    public String wrappedByJsonObject(String query) {
        return String.format("JSON_OBJECT(%s)", query);
    }

    public String wrappedByJsonArray(String query) {
        return String.format("JSON_ARRAY(%s)", query);
    }

    public String getSafetyJsonObject(String query) {
        return String.format("COALESCE(( %s ), JSON_OBJECT())", query);
    }

    public String getSafetyJsonArrayObject(String query) {
        return String.format("COALESCE(( %s ), JSON_ARRAY())", query);
    }

    public String joinColumns(String... column) {
        return String.join(", ",
                List.of(column).stream()
                        .filter(value -> !value.isEmpty()).collect(Collectors.toList()));
    }

    public String getBlankOrColumns(Boolean condition, String inputStr) {
        return condition ? inputStr : "";
    }

    public String generateCustomColumns(String[] fields, String prefix) {
        return Arrays.stream(fields)
                .map(field -> prefix + "." + field + " AS " + prefix + "_" + field)
                .collect(Collectors.joining(", "));
    }

}
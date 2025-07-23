package com.bp.api.builders;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

@Component
public class QueryStringBuilder {
    public String prefix;
    public List<String> columnList;

    public QueryStringBuilder() {
        this.prefix = "";
        this.columnList = new ArrayList<String>();
    }

    public QueryStringBuilder setPrefix(String prefix) {
        this.prefix = prefix;
        return this;
    }

    public QueryStringBuilder setColumn(String... columns) {
        for (int i = 0; i < columns.length; i++) {
            this.columnList.add(columns[i].trim());
        }
        return this;
    }

    public String getQueryColumns() {
        return String.join(", ",
                this.columnList.stream().map(value -> {
                    String column = !this.prefix.isBlank() ? "'" + value + "', " : "";
                    return String.format("%s%s.%s", column, this.prefix, value);
                })
                        .collect(Collectors.toList()));
    }

    public String getQueryJoinColumnSafetyAsJson(String query) {
        List<String> resultColumnList = new ArrayList<String>();
        for (int i = 0; i < this.columnList.size(); i++) {
            resultColumnList
                    .add(String.format("'%s', %s.%s", this.columnList.get(i), this.prefix, this.columnList.get(i)));
        }
        return String.format("IF(%s.id IS NOT NULL, JSON_OBJECT(%s, %s), JSON_OBJECT())", this.prefix, query,
                String.join(", ", resultColumnList));
    }

    public String getQueryJoinColumnSafetyAsJson() {
        List<String> resultColumnList = new ArrayList<String>();
        for (int i = 0; i < this.columnList.size(); i++) {
            resultColumnList
                    .add(String.format("'%s', %s.%s", this.columnList.get(i), this.prefix, this.columnList.get(i)));
        }
        return String.format("IF(%s.id IS NOT NULL, JSON_OBJECT(%s), JSON_OBJECT())", this.prefix,
                String.join(", ", resultColumnList));
    }

    public String getQueryJoinColumnSafetyAsJsonArray(String query) {
        List<String> resultColumnList = new ArrayList<String>();
        for (int i = 0; i < this.columnList.size(); i++) {
            resultColumnList
                    .add(String.format("'%s', %s.%s", this.columnList.get(i), this.prefix, this.columnList.get(i)));
        }
        return String.format("IF(COUNT(DISTINCT %s.id) > 0, JSON_ARRAYAGG(DISTINCT JSON_OBJECT(%s, %s)), JSON_ARRAY())",
                this.prefix, query,
                String.join(", ", resultColumnList));
    }

    public String getQueryJoinColumnSafetyAsNestedJson(String query) {
        List<String> resultColumnList = new ArrayList<String>();
        for (int i = 0; i < this.columnList.size(); i++) {
            resultColumnList
                    .add(String.format("'%s', %s.%s", this.columnList.get(i), this.prefix, this.columnList.get(i)));
        }
        return String.format("COALESCE((%s), JSON_ARRAY())", query,
                String.join(", ", resultColumnList));
    }

    public String getQueryJoinColumnSafetyAsJsonArray() {
        List<String> resultColumnList = new ArrayList<String>();
        for (int i = 0; i < this.columnList.size(); i++) {
            resultColumnList
                    .add(String.format("'%s', %s.%s", this.columnList.get(i), this.prefix, this.columnList.get(i)));
        }
        return String.format("IF(COUNT(DISTINCT %s.id) > 0, JSON_ARRAYAGG(DISTINCT JSON_OBJECT(%s)), JSON_ARRAY())",
                this.prefix,
                String.join(", ", resultColumnList));
    }

    public String getQueryJoinColumnSafetyAsJsonArrayNoId(String id, String query) {
        List<String> resultColumnList = new ArrayList<String>();
        for (int i = 0; i < this.columnList.size(); i++) {
            resultColumnList
                    .add(String.format("'%s', %s.%s", this.columnList.get(i), this.prefix, this.columnList.get(i)));
        }
        return String.format("IF(COUNT(%s.%s) > 0, JSON_ARRAYAGG(JSON_OBJECT(%s, %s)), JSON_ARRAY())",
                this.prefix, id, query,
                String.join(", ", resultColumnList));
    }

    public String getQueryJoinColumnSafetyAsJsonArrayNoId(String id) {
        List<String> resultColumnList = new ArrayList<String>();
        for (int i = 0; i < this.columnList.size(); i++) {
            resultColumnList
                    .add(String.format("'%s', %s.%s", this.columnList.get(i), this.prefix, this.columnList.get(i)));
        }
        return String.format("IF(COUNT(%s.%s) > 0, JSON_ARRAYAGG(JSON_OBJECT(%s)), JSON_ARRAY())",
                this.prefix, id,
                String.join(", ", resultColumnList));
    }

    public String getQueryJoinColumnSafetyAsArray() {
        List<String> resultColumnList = new ArrayList<String>();
        for (int i = 0; i < this.columnList.size(); i++) {
            resultColumnList.add(String.format("%s", this.columnList.get(i)));
        }
        return String.format("IF(COUNT(%s.id) != NULL, JSON_ARRAYAGG(%s), JSON_ARRAY())", this.prefix,
                String.join(", ", resultColumnList));
    }

    public String buildOracleJsonObject(Map<String, String> fields) {
        return fields.entrySet().stream()
                .map(e -> "'\"" + e.getKey() + "\":' || '\"' || " + e.getValue() + " || '\"'")
                .collect(Collectors.joining(" || ',' || ", "'{' || ", " || '}'"));
    }
}

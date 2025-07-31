package com.bp.api.helpers;

import java.sql.*;
import java.util.*;

import com.bp.api.models.MappingNode;

public class MappingHelper {

    private static void processChildren(ResultSet rs, Map<String, Object> parentMap, MappingNode parentNode)
            throws SQLException {
        for (MappingNode child : parentNode.children) {
            Object childId = rs.getObject(child.idField);

            if (!parentMap.containsKey(child.fieldName)) {
                if (child.isCollection) {
                    parentMap.put(child.fieldName, new ArrayList<>());
                } else {
                    parentMap.put(child.fieldName, new LinkedHashMap<String, Object>());
                }
            }

            if (childId == null)
                continue;

            Map<String, Object> childRow = extractRow(rs, child.alias, child.columns);

            if (child.isCollection) {
                List<Map<String, Object>> list = (List<Map<String, Object>>) parentMap.get(child.fieldName);

                if (!list.contains(childRow)) {
                    list.add(childRow);
                    processChildren(rs, childRow, child);
                }
            } else {
                parentMap.put(child.fieldName, childRow);
                processChildren(rs, childRow, child);
            }
        }
    }

    public static List<Map<String, Object>> mapResultSet(ResultSet rs, MappingNode root) throws SQLException {
        Map<Object, Map<String, Object>> rootMap = new LinkedHashMap<>();

        while (rs.next()) {
            Object rootId = root.idField != null ? rs.getObject(root.idField) : UUID.randomUUID();

            Map<String, Object> rootRow = rootMap.computeIfAbsent(rootId, id -> {
                try {
                    Map<String, Object> map = extractRow(rs, root.alias, root.columns);

                    for (MappingNode child : root.children) {
                        if (child.isCollection) {
                            map.put(child.fieldName, new ArrayList<>());
                        } else {
                            map.put(child.fieldName, new LinkedHashMap<String, Object>());
                        }
                    }
                    return map;
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            });

            processChildren(rs, rootRow, root);
        }

        return new ArrayList<>(rootMap.values());
    }

    private static Map<String, Object> extractRow(ResultSet rs, String alias, List<String> columns)
            throws SQLException {
        Map<String, Object> map = new LinkedHashMap<>();
        for (String col : columns) {
            String colAlias = alias + "_" + col;
            Object value = rs.getObject(colAlias);
            map.put(col, value);
        }
        return map;
    }

}

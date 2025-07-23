package com.bp.api.helpers;

import java.sql.*;
import java.util.*;

import com.bp.api.models.MappingNode;

public class MappingHelper {

    public static List<Map<String, Object>> mapResultSet(ResultSet rs, MappingNode root) throws SQLException {
        Map<Object, Map<String, Object>> rootMap = new LinkedHashMap<>();

        while (rs.next()) {
            Object rootId = rs.getObject(root.idField);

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

            for (MappingNode child : root.children) {
                Object childId = rs.getObject(child.idField);

                // If childId is null, skip adding child data, but the empty list/object is
                // already initialized above
                if (childId == null)
                    continue;

                Map<String, Object> childRow = extractRow(rs, child.alias, child.columns);

                if (child.isCollection) {
                    List<Map<String, Object>> list = (List<Map<String, Object>>) rootRow.get(child.fieldName);
                    if (!list.contains(childRow)) {
                        list.add(childRow);
                    }
                } else {
                    rootRow.put(child.fieldName, childRow);
                }
            }
        }

        // After processing all rows, all parents will have empty list/object if no
        // children found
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

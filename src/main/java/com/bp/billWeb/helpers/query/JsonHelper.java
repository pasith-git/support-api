package com.bp.billWeb.helpers.query;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class JsonHelper {
    public static JsonNode parseNestedJsonStrings(JsonNode rootNode, ObjectMapper objectMapper) {
        if (rootNode.isObject()) {
            ObjectNode objectNode = (ObjectNode) rootNode;
            objectNode.fieldNames().forEachRemaining(fieldName -> {
                JsonNode childNode = objectNode.get(fieldName);
                JsonNode convertedNode = parseNestedJsonStrings(childNode, objectMapper);
                objectNode.set(fieldName, convertedNode);
            });
        } else if (rootNode.isArray()) {
            ArrayNode arrayNode = (ArrayNode) rootNode;
            for (int i = 0; i < arrayNode.size(); i++) {
                JsonNode childNode = arrayNode.get(i);
                JsonNode convertedNode = parseNestedJsonStrings(childNode, objectMapper);
                arrayNode.set(i, convertedNode);
            }
        } else if (rootNode.isTextual()) {
            String textValue = rootNode.textValue();
            try {
                JsonNode parsedNode = objectMapper.readTree(textValue);

                return parseNestedJsonStrings(parsedNode, objectMapper);
            } catch (Exception e) {
            }
        }
        return rootNode;
    }

}

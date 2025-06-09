package com.bp.api.helpers;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ReflectionHelper {

    @Autowired
    private ObjectMapper objectMapper;

    public Map<String, Object> toMap(Object obj) throws Exception {
        Map<String, Object> map = new LinkedHashMap<>();
        try {
            for (Field field : obj.getClass().getDeclaredFields()) {
                JsonProperty annotation = field.getAnnotation(JsonProperty.class);
                String fieldName = field.getName();

                if (annotation != null) {
                    fieldName = annotation.value();
                }

                field.setAccessible(true);
                map.put(fieldName, field.get(obj));
            }
        } catch (IllegalAccessException e) {
            throw e;
        }
        return map;
    }

    public <T> List<Map<String, Object>> convertWithPrefix(List<T> list, String prefix) {
        List<Map<String, Object>> rawList = objectMapper.convertValue(
                list,
                objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));

        return rawList.stream()
                .map(originalMap -> {
                    Map<String, Object> prefixedMap = new LinkedHashMap<>();
                    for (Map.Entry<String, Object> entry : originalMap.entrySet()) {
                        prefixedMap.put(prefix + entry.getKey(), entry.getValue());
                    }
                    return prefixedMap;
                })
                .collect(Collectors.toList());
    }

    public <T> List<Map<String, Object>> convertWithPrefix(List<T> list, String prefix, Object falsyValue) {
        List<Map<String, Object>> rawList = objectMapper.convertValue(
                list,
                objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));

        return rawList.stream()
                .map(originalMap -> {
                    Map<String, Object> prefixedMap = new LinkedHashMap<>();
                    for (Map.Entry<String, Object> entry : originalMap.entrySet()) {
                        prefixedMap.put(prefix + entry.getKey(),
                                entry.getValue() != null ? entry.getValue() : falsyValue);
                    }
                    return prefixedMap;
                })
                .collect(Collectors.toList());
    }

}

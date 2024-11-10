package com.pinpype.batman.models;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SubscriptionPlan {
    private Long id;
    private String name;
    private BigDecimal price;
    private Integer durationInDays;
    private String description;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    @ToString.Exclude
    private Map<String, Object> dynamicProperties = new LinkedHashMap<>();


    public void removeProperty(String key) {
        dynamicProperties.remove(key);
    }

    public Object getProperty(String key) {
        return dynamicProperties.get(key);
    }

    public void setProperty(String key, Object value) {
        dynamicProperties.put(key, value);
    }

    public void setId(Long id) {
        this.id = id;
        this.setProperty("id", id);
    }

    public void setName(String name) {
        this.name = name;
        this.setProperty("name", name);
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
        this.setProperty("price", price);
    }

    public void setDescription(String description) {
        this.description = description;
        this.setProperty("description", description);
    }

    public void setDurationInDays(Integer durationInDays) {
        this.durationInDays = durationInDays;
        this.setProperty("duration_in_days", durationInDays);
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
        this.setProperty("created_at", createdAt);
    }

    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
        this.setProperty("updated_at", updatedAt);
    }
}

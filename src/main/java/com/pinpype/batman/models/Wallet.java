package com.pinpype.batman.models;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Wallet {
    private Long id;
    private String name;
    private String refNumber;
    private BigDecimal amount;
    private Boolean isActive;
    private Boolean isDeleted;
    private Long userId;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private Set<User> users = new HashSet<>();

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

    public void setRefNumber(String refNumber) {
        this. refNumber =  refNumber;
        this.setProperty("ref_number",  refNumber);
    }

    public void setAmount(BigDecimal amount) {
        this. amount =  amount;
        this.setProperty("amount",  amount);
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
        this.setProperty("is_active", isActive);
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
        this.setProperty("is_deleted", isDeleted);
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

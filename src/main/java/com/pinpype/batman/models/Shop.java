package com.pinpype.batman.models;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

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
public class Shop {
    private Long id;
    private Long subscriptionTrackingId;
    private String name;
    private String description;
    private String address;
    private String phone;
    private String email;
    private String website;
    private String logoImagePath;
    private Boolean isActive;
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

    public void setSubscriptionTrackingId(Long subscriptionTrackingId) {
        this.subscriptionTrackingId = subscriptionTrackingId;
        this.setProperty("subscription_tracking_id", subscriptionTrackingId);
    }

    public void setName(String name) {
        this.name = name;
        this.setProperty("name", name);
    }

    public void setDescription(String description) {
        this.description = description;
        this.setProperty("description", description);
    }

    public void setAddress(String address) {
        this.address = address;
        this.setProperty("address", address);
    }

    public void setPhone(String phone) {
        this.phone = phone;
        this.setProperty("phone", phone);
    }

    public void setEmail(String email) {
        this.email = email;
        this.setProperty("email", email);
    }

    public void setWebsite(String website) {
        this.website = website;
        this.setProperty("website", website);
    }

    public void setLogoImagePath(String logoImagePath) {
        this.logoImagePath = logoImagePath;
        this.setProperty("logo_image_path", logoImagePath);
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
        this.setProperty("is_active", isActive);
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

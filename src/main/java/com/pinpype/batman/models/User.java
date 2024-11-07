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
public class User {
    private Long id;
    private String username;
    private String password;
    private String email;
    private Boolean isDeleted;
    private Boolean isActive;
    private OffsetDateTime lastLogin;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private Set<Role> roles = new HashSet<>();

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

    public void setUsername(String username) {
        this.username = username;
        this.setProperty("username", username);
    }

    public void setEmail(String email) {
        this.email = email;
        this.setProperty("email", email);
    }

    public void setPassword(String password) {
        this.password = password;
        this.setProperty("password", password);
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
        this.setProperty("is_deleted", isDeleted);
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

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
        this.setProperty("roles", roles);
    }
}

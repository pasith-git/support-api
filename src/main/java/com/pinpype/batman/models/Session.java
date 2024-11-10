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
public class Session {
    private Long id;
    private String authToken;
    private OffsetDateTime authTokenExpiry;
    private String refreshToken;
    private OffsetDateTime refreshTokenExpiry;
    private String ipAddress;
    private String userAgent;
    private Long userId;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private User user = new User();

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

    public void setAuthToken(String authToken) {
        this.authToken = authToken;
        this.setProperty("auth_token", authToken);
    }

    public void setAuthTokenExpiry(OffsetDateTime authTokenExpiry) {
        this.authTokenExpiry = authTokenExpiry;
        this.setProperty("auth_token_expiry", authTokenExpiry);
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
        this.setProperty("refresh_token", refreshToken);
    }

    public void setRefreshTokenExpiry(OffsetDateTime refreshTokenExpiry) {
        this.refreshTokenExpiry = refreshTokenExpiry;
        this.setProperty("refresh_token_expiry", refreshTokenExpiry);
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
        this.setProperty("is_active", ipAddress);
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
        this.setProperty("user_agent", userAgent);
    }

    public void setUser(User user) {
        this.user = user;
        this.setProperty(" user", user);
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

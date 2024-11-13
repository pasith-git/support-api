package com.pinpype.batman.models;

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
public class Gallery {
    private Long id;
    private String title;
    private String description;
    private String imagePath;
    private Long relatedId;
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

    public void setTitle(String title) {
        this.title = title;
        this.setProperty(" title", title);
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
        this.setProperty(" image_path", imagePath);
    }

    public void setDescription(String description) {
        this.description = description;
        this.setProperty(" description", description);
    }

    public void setRelatedId(Long relatedId) {
        this.relatedId = relatedId;
        this.setProperty(" related_id", relatedId);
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

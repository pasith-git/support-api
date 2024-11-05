package com.pinpype.batman.models;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Role {
    private Long id;
    private String name;
    private String description;
    private Boolean isDeleted;
    private Boolean isActive;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private Set<User> users = new HashSet<>();
}

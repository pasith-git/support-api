package com.pinpype.batman.models.projectors;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.pinpype.batman.models.RoleAccessor;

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
@JsonIgnoreProperties(ignoreUnknown = true)
public class CheckPointProjector {

    private Long userId;

    private UserProjector user = new UserProjector();

    private UserProjector getUser() {
        return this.user;
    }

    public Long getId() {
        return this.user.getId();
    }

    public String getUsername() {
        return this.user.getUsername();
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    public LocalDateTime getCreatedAt() {
        return this.user.getCreatedAt();
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    public LocalDateTime getUpdatedAt() {
        return this.user.getUpdatedAt();
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    public LocalDateTime getLastLogin() {
        return this.user.getLastLogin();
    }

    public List<String> getRoleNames() {
        return this.user.getRoles().stream().map(v -> v.getName().toUpperCase()).collect(Collectors.toList());
    }

    public Boolean getIsSuperadmin() {
        return this.getRoleNames().contains(RoleAccessor.SUPERADMIN);
    }

}

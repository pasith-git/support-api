package com.pinpype.batman.dto;

import com.pinpype.batman.dto.validators.Trimmed;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class UpdateRoleDto {
    @NotBlank(message = "Name is required")
    @Trimmed
    private String name;

    private String description;

    private Boolean isDeleted = false;

    private Boolean clearDescription = false;

}
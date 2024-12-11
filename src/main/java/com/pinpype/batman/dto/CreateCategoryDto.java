package com.pinpype.batman.dto;

import java.util.HashSet;
import java.util.Set;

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
public class CreateCategoryDto {
    @NotBlank(message = "Name is required")
    @Trimmed
    private String name;

    private Set<Long> shopIds = new HashSet<Long>();

    @Trimmed
    private String description;

    private Boolean isDeleted = false;

}
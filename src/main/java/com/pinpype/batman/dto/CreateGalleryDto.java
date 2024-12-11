package com.pinpype.batman.dto;

import com.pinpype.batman.dto.validators.Trimmed;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class CreateGalleryDto {
    @NotBlank(message = "Title is required")
    @Trimmed
    private String title;

    private String description;

    @Trimmed
    private String imagePath;

    @NotNull
    private Long relatedId;
}
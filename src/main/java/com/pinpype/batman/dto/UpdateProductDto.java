package com.pinpype.batman.dto;

import java.util.HashSet;
import java.util.Set;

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
public class UpdateProductDto {
    @Trimmed
    private String name;

    @Trimmed
    private String originalMainImageFileName;

    @Trimmed
    private String mainImagePath;

    @NotNull
    private Long categoryId;

    @NotNull
    private Long typeId;

    private Long brandId;

    private String description;

    private Boolean isDeleted;

    private Set<Long> shopIds = new HashSet<Long>();

    private Boolean clearOriginalMainImageFileName = false;
    private Boolean clearMainImagePath = false;
    private Boolean clearBrand = false;
    private Boolean clearShops = false;
    private Boolean clearDescription = false;

}
package com.pinpype.batman.dto;


import java.util.HashSet;
import java.util.Set;

import com.pinpype.batman.dto.validators.Trimmed;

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
public class UpdateCategoryDto {
    @Trimmed
    private String name;

    private Set<Long> shopIds = new HashSet<Long>();

    @Trimmed
    private String description;

    private Boolean isDeleted;

    private Boolean clearShops = false;
    private Boolean clearDescription = false;

}
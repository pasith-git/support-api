package com.bp.api.dto;

import com.bp.api.dto.validators.Trimmed;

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
public class CreateComparisonDto {
    @NotBlank
    @Trimmed
    private String startDate;

    @NotBlank
    @Trimmed
    private String endDate;
}

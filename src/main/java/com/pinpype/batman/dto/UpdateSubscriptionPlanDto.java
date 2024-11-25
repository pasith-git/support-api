package com.pinpype.batman.dto;

import java.math.BigDecimal;

import com.pinpype.batman.dto.validators.Trimmed;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class UpdateSubscriptionPlanDto {
    @NotBlank(message = "Name is required")
    @Trimmed
    private String name;

    @DecimalMax(value = "9999999999999.99", inclusive = true, message = "Price must be less than or equal to 9999999999999.99")
    @Digits(integer = 15, fraction = 2, message = "Price must be a valid decimal number with up to 13 integer digits and 2 fractional digits")
    private BigDecimal price;

    private Integer durationInDays;

    private Integer shopLimit;
    private Integer userLimit;

    private String description;

    private Boolean clearDescription;
}

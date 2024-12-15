package com.pinpype.batman.dto;

import java.math.BigDecimal;

import com.pinpype.batman.dto.validators.Trimmed;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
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
public class CreateVatDto {
    @NotBlank
    @Trimmed
    private String name;

    @DecimalMax(value = "9999999999999.99", inclusive = true, message = "Rate must be less than or equal to 9999999999999.99")
    @Digits(integer = 15, fraction = 2, message = "Rate must be a valid decimal number with up to 13 integer digits and 2 fractional digits")
    private BigDecimal rate;

    @NotBlank
    @Trimmed
    private String description;

    private Boolean isDeleted = false;

}

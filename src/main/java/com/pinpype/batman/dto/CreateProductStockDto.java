package com.pinpype.batman.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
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
public class CreateProductStockDto {

    @DecimalMax(value = "9999999999999.99", inclusive = true, message = "Amount must be less than or equal to 9999999999999.99")
    @Digits(integer = 15, fraction = 2, message = "Amount must be a valid decimal number with up to 13 integer digits and 2 fractional digits")
    private BigDecimal price = new BigDecimal("0.00");

    private Integer quantity = 0;

    @NotNull
    private Long productId;

    @NotNull
    private Long currencyId;

    @NotNull
    private Long sizeId;

    private String description;

    @NotNull
    private Long shopId;

    private Boolean isDeleted = false;

}
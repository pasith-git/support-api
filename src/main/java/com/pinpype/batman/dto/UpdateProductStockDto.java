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
public class UpdateProductStockDto {

    @DecimalMax(value = "9999999999999.99", inclusive = true, message = "Amount must be less than or equal to 9999999999999.99")
    @Digits(integer = 15, fraction = 2, message = "Amount must be a valid decimal number with up to 13 integer digits and 2 fractional digits")
    private BigDecimal price;

    private Integer quantity;

    private Long productId;

    private Long currencyId;

    private Long sizeId;

    private Long shopId;

    private String description;

    private Boolean clearDescription = false;

    private String action;


    private Boolean isDeleted;

}
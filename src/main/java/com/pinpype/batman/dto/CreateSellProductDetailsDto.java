package com.pinpype.batman.dto;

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
public class CreateSellProductDetailsDto {

    @NotNull
    private Integer quantity;

    @NotNull
    private Long productStockId;
}

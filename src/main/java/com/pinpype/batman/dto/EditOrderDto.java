package com.pinpype.batman.dto;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

import com.pinpype.batman.dto.validators.ValidEnum;
import com.pinpype.batman.models.OrderStatus;
import com.pinpype.batman.models.PaymentType;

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
public class EditOrderDto {

    @NotNull
    private Long orderId;

    private Set<CreateSellProductDetailsDto> details = new HashSet<>();

    @ValidEnum(enumClass = OrderStatus.class, isNullable = true)
    private String status;

    @ValidEnum(enumClass = PaymentType.class, isNullable = true)
    private String paymentType;

    private String description;

    private BigDecimal receivedAmount;

}
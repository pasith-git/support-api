package com.pinpype.batman.dto;

import java.math.BigDecimal;
import java.util.Set;

import com.pinpype.batman.dto.validators.ValidEnum;
import com.pinpype.batman.models.OrderStatus;
import com.pinpype.batman.models.PaymentType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class CreateSellProductsDto {

    @NotNull
    @Size(min = 1)
    private Set<CreateSellProductDetailsDto> details;

    @NotNull
    private BigDecimal receivedAmount;

    @ValidEnum(enumClass = OrderStatus.class)
    private String status;

    @ValidEnum(enumClass = PaymentType.class)
    private String paymentType;

    private Long customerId;

    private String description;

    private String orderRef;

}

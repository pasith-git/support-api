package com.pinpype.batman.dto;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import com.pinpype.batman.dto.validators.ValidDateFormat;
import com.pinpype.batman.dto.validators.ValidEnum;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.models.OrderStatus;
import com.pinpype.batman.models.PaymentType;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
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
public class UpdateOrderDto {
    private String orderRef;

    @DecimalMax(value = "9999999999999.99", inclusive = true, message = "Total price must be less than or equal to 9999999999999.99")
    @Digits(integer = 15, fraction = 2, message = "Total price must be a valid decimal number with up to 13 integer digits and 2 fractional digits")
    private BigDecimal totalPrice;

    @DecimalMax(value = "9999999999999.99", inclusive = true, message = "Total price with vat must be less than or equal to 9999999999999.99")
    @Digits(integer = 15, fraction = 2, message = "Total price with vat must be a valid decimal number with up to 13 integer digits and 2 fractional digits")
    private BigDecimal totalPriceWithVat = new BigDecimal("0.00");

    private String description;

    @ValidEnum(enumClass = OrderStatus.class, isNullable = true)
    private String status;

    @ValidEnum(enumClass = PaymentType.class, isNullable = true)
    private String paymentType;

    @DecimalMax(value = "9999999999999.99", inclusive = true, message = "Received amount must be less than or equal to 9999999999999.99")
    @Digits(integer = 15, fraction = 2, message = "Received amount must be a valid decimal number with up to 13 integer digits and 2 fractional digits")
    private BigDecimal receivedAmount;

    @ValidDateFormat(format = DateHelper.DATE_TIME, allowNull = false)
    private String operatedAt;

    private Long operatedId;

    private Long customerId;

    private Long vatId;

    private Boolean isDeleted;

    private Boolean clearDescription = false;
    private Boolean clearPaymentType = false;
    private Boolean clearReceivedAmount = false;
    private Boolean clearOperatedAt = false;
    private Boolean clearOperated = false;
    private Boolean clearCustomer = false;
    private Boolean clearVat = false;
    private Boolean clearTotalPriceWithVat = false;

    private Set<CreateOrderDetailDto> orderDetails = new HashSet<>();

}

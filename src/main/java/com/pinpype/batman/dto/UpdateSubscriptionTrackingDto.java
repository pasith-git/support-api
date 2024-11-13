package com.pinpype.batman.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.pinpype.batman.dto.validators.ValidDateFormat;
import com.pinpype.batman.dto.validators.ValidEnum;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.models.SubscriptionTrackingStatus;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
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
public class UpdateSubscriptionTrackingDto {

    @NotBlank
    private Long userId;

    @NotBlank
    private Long subscriptionPaymentId;

    @DecimalMax(value = "9999999999999.99", inclusive = true, message = "Amount paid must be less than or equal to 9999999999999.99")
    @Digits(integer = 15, fraction = 2, message = "Amount paid must be a valid decimal number with up to 13 integer digits and 2 fractional digits")
    private BigDecimal amountPaid = new BigDecimal("0.00");

    @ValidEnum(enumClass = SubscriptionTrackingStatus.class)
    private SubscriptionTrackingStatus status;

    /*
     * @ValidDateFormat(format = DateHelper.DATE_TIME)
     * private OffsetDateTime startDate;
     * 
     * @ValidDateFormat(format = DateHelper.DATE_TIME)
     * private OffsetDateTime endDate;
     */
    private OffsetDateTime startDate;

    private OffsetDateTime endDate;

    private String description;

    private Boolean clearDescription;

    private Boolean autoRenew;

    private Integer shopLimit;
    private Integer currentShopCount;

    private String shopLimitAction;
    private String currentShopCountAction;

}

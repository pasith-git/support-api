package com.pinpype.batman.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
public class CreateSubscriptionTrackingDto {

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
     * private LocalDateTime startDate;
     * 
     * @ValidDateFormat(format = DateHelper.DATE_TIME)
     * private LocalDateTime endDate;
     */

    private Integer shopLimit = 1;
    private Integer currentShopCount = 0;

    private Integer userLimit = 1;
    private Integer currentUserCount = 0;

    @ValidDateFormat(format = DateHelper.DATE_TIME)
    private String startDate;

    @ValidDateFormat(format = DateHelper.DATE_TIME)
    private String endDate;

    private String description;

    private Boolean autoRenew;
}
package com.pinpype.batman.models.projectors;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.pinpype.batman.models.SubscriptionPayment;
import com.pinpype.batman.models.SubscriptionTrackingStatus;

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
@JsonIgnoreProperties(ignoreUnknown = true)
public class SubscriptionTrackingProjector {
    private Long id;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endDate;
    private BigDecimal amountPaid;
    private SubscriptionTrackingStatus status;
    private Set<ShopProjector> shops = new LinkedHashSet<>();
    private Integer shopLimit;
    private Integer userLimit;
    private Integer currentShopCount;
    private Integer currentUserCount;
    private Long subscriptionPaymentId;
    private SubscriptionPayment subscriptionPayment = new SubscriptionPayment();
}

package com.pinpype.batman.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonFormat;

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
public class SubscriptionTracking {
    private Long id;
    private Long userId;
    private Long subscriptionPaymentId;
    private BigDecimal amountPaid;
    private SubscriptionTrackingStatus status;
    private String description;
    private Boolean autoRenew;
    private Integer shopLimit;
    private Integer userLimit;
    private Integer currentShopCount;
    private Integer currentUserCount;

    private Set<Shop> shops = new HashSet<>();
    private SubscriptionPayment subscriptionPayment = new SubscriptionPayment();

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}

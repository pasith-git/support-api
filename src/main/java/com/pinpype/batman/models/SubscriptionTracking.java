package com.pinpype.batman.models;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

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
    private OffsetDateTime startDate;
    private OffsetDateTime endDate;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    @ToString.Exclude
    private Map<String, Object> dynamicProperties = new LinkedHashMap<>();

    public void removeProperty(String key) {
        dynamicProperties.remove(key);
    }

    public Object getProperty(String key) {
        return dynamicProperties.get(key);
    }

    public void setProperty(String key, Object value) {
        dynamicProperties.put(key, value);
    }

    public void setId(Long id) {
        this.id = id;
        this.setProperty("id", id);
    }

    public void setUserId(Long userId) {
        this.userId = userId;
        this.setProperty("user_id", userId);
    }

    public void setSubscriptionPaymentId(Long subscriptionPaymentId) {
        this.subscriptionPaymentId = subscriptionPaymentId;
        this.setProperty("subscription_payment_id", subscriptionPaymentId);
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
        this.setProperty("amount_paid", amountPaid);
    }

    public void setStatus(SubscriptionTrackingStatus status) {
        this.status = status;
        this.setProperty("status", status);
    }

    public void setDescription(String description) {
        this.description = description;
        this.setProperty("description", description);
    }

    public void setAutoRenew(Boolean autoRenew) {
        this.autoRenew = autoRenew;
        this.setProperty("auto_renew", autoRenew);
    }

    public void setStartDate(OffsetDateTime startDate) {
        this.startDate = startDate;
        this.setProperty("start_date", startDate);
    }

    public void setEndDate(OffsetDateTime endDate) {
        this.endDate = endDate;
        this.setProperty("end_date", endDate);
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
        this.setProperty("created_at", createdAt);
    }

    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
        this.setProperty("updated_at", updatedAt);
    }
}

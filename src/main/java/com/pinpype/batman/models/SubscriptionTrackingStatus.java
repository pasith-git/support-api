package com.pinpype.batman.models;

public enum SubscriptionTrackingStatus {
    ACTIVE("ACTIVE"),
    EXPIRED("EXPIRED"),
    CANCELED("CANCELED"),
    PAUSED("PAUSED");

    private final String value;

    SubscriptionTrackingStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static SubscriptionTrackingStatus fromValue(String value) {
        for (SubscriptionTrackingStatus subscriptionTrackingStatus : SubscriptionTrackingStatus.values()) {
            if (subscriptionTrackingStatus.value.equalsIgnoreCase(value)) {
                return subscriptionTrackingStatus;
            }
        }
        throw new IllegalArgumentException("Unknown subscription tracking status: " + value);
    }
}

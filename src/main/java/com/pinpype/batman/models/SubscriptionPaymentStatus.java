package com.pinpype.batman.models;

public enum SubscriptionPaymentStatus {
    UPGRADE("UPGRADE"),
    DOWNGRADE("DOWNGRADE"),
    NORMAL("NORMAL"),
    RENEW("RENEW"),
    CANCEL("CANCEL");

    private final String value;

    SubscriptionPaymentStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static SubscriptionPaymentStatus fromValue(String value) {
        for (SubscriptionPaymentStatus subscriptionPaymentStatus : SubscriptionPaymentStatus.values()) {
            if (subscriptionPaymentStatus.value.equalsIgnoreCase(value)) {
                return subscriptionPaymentStatus;
            }
        }
        throw new IllegalArgumentException("Unknown subscription payment status: " + value);
    }
}

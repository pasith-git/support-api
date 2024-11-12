package com.pinpype.batman.models;

public enum WalletProcessType {
    DEPOSIT("DEPOSIT"),
    WITHDRAWAL("WITHDRAWAL"),
    DEDUCT("DEDUCT"),
    TRANSFER("TRANSFER");

    private final String value;

    WalletProcessType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static WalletProcessType fromValue(String value) {
        for (WalletProcessType transactionType : WalletProcessType.values()) {
            if (transactionType.value.equalsIgnoreCase(value)) {
                return transactionType;
            }
        }
        throw new IllegalArgumentException("Unknown wallet process type: " + value);
    }
}

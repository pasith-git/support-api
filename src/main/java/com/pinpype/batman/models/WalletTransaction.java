package com.pinpype.batman.models;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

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
public class WalletTransaction {
    private Long id;
    private Long walletId;
    private WalletProcessType transactionType;
    private BigDecimal amount;
    private String description;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private Set<Wallet> wallets = new HashSet<>();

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

    public void setWalletId(Long walletId) {
        this.walletId = walletId;
        this.setProperty("wallet_id", walletId);
    }

    public void setTransactionType(WalletProcessType transactionType) {
        this.transactionType = transactionType;
        this.setProperty("transaction_type", transactionType);
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
        this.setProperty("amount", amount);
    }

    public void setDescription(String description) {
        this.description = description;
        this.setProperty("description", description);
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

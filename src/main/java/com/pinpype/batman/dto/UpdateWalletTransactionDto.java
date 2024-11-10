package com.pinpype.batman.dto;

import java.math.BigDecimal;

import com.pinpype.batman.dto.validators.ValidEnum;
import com.pinpype.batman.models.WalletProcessType;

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
public class UpdateWalletTransactionDto {
    private Long id;
    private Long walletId;

    @ValidEnum(enumClass = WalletProcessType.class)
    private WalletProcessType transactionType;

    @DecimalMax(value = "9999999999999.99", inclusive = true, message = "Amount must be less than or equal to 9999999999999.99")
    @Digits(integer = 15, fraction = 2, message = "Amount must be a valid decimal number with up to 13 integer digits and 2 fractional digits")
    private BigDecimal amount;

    private String description; 
    
    private String action;
}

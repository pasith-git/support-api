package com.bp.api.dto;

import java.math.BigDecimal;

import com.bp.api.dto.validators.Trimmed;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.DecimalMin;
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
public class PaymentDto {
    @NotBlank
    @Trimmed
    private String xref;

    @NotBlank
    @Trimmed
    @JsonProperty("provider_code")
    private String providerCode;

    @NotBlank
    @Trimmed
    @JsonProperty("consumer_no")
    private String consumerNo;

    @NotBlank
    @Trimmed
    private String signature;

    @DecimalMin(value = "1")
    @Digits(integer = 15, fraction = 0)
    private BigDecimal amount = new BigDecimal(1);

    @JsonIgnore
    @JsonProperty("ignore_acc_no")
    private String accNo;

    @JsonIgnore
    @JsonProperty("ignore_acct_ccy")
    private String acctCcy;

    @JsonIgnore
    @JsonProperty("ignore_acct_type")
    private String acctType;
}

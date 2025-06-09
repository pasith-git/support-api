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
public class ReverseDto {
    @NotBlank
    @Trimmed
    private String xref;

    @JsonIgnore
    @JsonProperty("ignore_amount")
    private BigDecimal amount = new BigDecimal(1);

    @JsonIgnore
    @JsonProperty("ignore_original_xref")
    private String originalXref;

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
    @JsonProperty("statement_bill_no")
    private String statementBillNo;

    @NotBlank
    @Trimmed
    private String signature;

}

package com.bp.api.dto;

import com.bp.api.dto.validators.Trimmed;
import com.bp.api.dto.validators.ValidDateFormat;
import com.bp.api.helpers.DateHelper;
import com.fasterxml.jackson.annotation.JsonProperty;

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
public class PaymentDetailsDto {

    @ValidDateFormat(format = DateHelper.LA_DATE, allowNull = false, inValidDateMessage = "pattern: dd/MM/yyyy")
    @JsonProperty("from_date")
    private String fromDate;

    @ValidDateFormat(format = DateHelper.LA_DATE, allowNull = false, inValidDateMessage = "pattern: dd/MM/yyyy")
    @JsonProperty("to_date")
    private String toDate;

    @NotBlank
    @Trimmed
    private String signature;
}
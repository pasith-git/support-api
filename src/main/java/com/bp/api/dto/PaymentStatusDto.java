package com.bp.api.dto;

import com.bp.api.dto.validators.Trimmed;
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
public class PaymentStatusDto {

    @NotBlank
    @Trimmed
    @JsonProperty("xref")
    private String xref;

    @NotBlank
    @Trimmed
    private String signature;
}
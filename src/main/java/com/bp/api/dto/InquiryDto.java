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
public class InquiryDto {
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

}
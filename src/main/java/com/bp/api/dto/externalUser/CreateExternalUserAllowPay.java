package com.bp.api.dto.externalUser;

import com.bp.api.dto.validators.Trimmed;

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
public class CreateExternalUserAllowPay {
    @NotBlank
    @Trimmed
    private String exSource;

    @NotBlank
    @Trimmed
    private String serviceCode;

    @NotBlank
    @Trimmed
    private String providerCode;

    @NotBlank
    @Trimmed
    private String status = "A";
}

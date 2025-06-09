package com.bp.api.dto.externalUser;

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
public class CreateExternalUserAllowIp {
    
    @JsonProperty("ex_source")
    @NotBlank
    @Trimmed
    private String exSource;

    @NotBlank
    @Trimmed
    private String ipAddress;

    @NotBlank
    @Trimmed
    private String status = "A";
}

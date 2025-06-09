package com.bp.api.dto.externalUser;

import java.util.List;

import com.bp.api.dto.validators.Trimmed;
import com.fasterxml.jackson.annotation.JsonIgnore;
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
public class CreateExternalUserDto {
    @NotBlank
    @Trimmed
    private String username;

    @JsonProperty("password")
    @NotBlank
    @Trimmed
    private String pwd;

    @JsonProperty("api_key")
    @NotBlank
    @Trimmed
    private String apiKey;

    @JsonIgnore
    private Long roleId;

    private List<CreateExternalUserProvider> providers = List.of();
    private List<CreateExternalUserAllowIp> allowIps = List.of();
    private List<CreateExternalUserAllowPay> allowPays = List.of();

}

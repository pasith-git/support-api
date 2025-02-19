package com.bp.billWeb.dto.billPayInternal;

import com.bp.billWeb.dto.validators.Trimmed;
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
public class GetUserInfoDto {
    @JsonProperty("exSource")
    @Trimmed
    @NotBlank
    private String exSource;

    @JsonProperty("xRef")
    @Trimmed
    @NotBlank
    private String xRef;

    @JsonProperty("userID")
    @Trimmed
    @NotBlank
    private String userID;
}

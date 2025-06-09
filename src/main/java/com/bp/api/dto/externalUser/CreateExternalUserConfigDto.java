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
public class CreateExternalUserConfigDto {
    @NotBlank
    @Trimmed
    private String username;

    @NotBlank
    @Trimmed
    private String deductMoney = "Y";

}
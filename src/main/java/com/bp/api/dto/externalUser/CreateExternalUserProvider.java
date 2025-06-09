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
public class CreateExternalUserProvider {
    @NotBlank
    @Trimmed
    private String codInstId;

    @NotBlank
    @Trimmed
    private String dbLink;

    @NotBlank
    @Trimmed
    private String providerGroup = "EXTERNAL";

    @NotBlank
    @Trimmed
    private String isDisabled = "N";

    @NotBlank
    @Trimmed
    private String acctNo;

    @NotBlank
    @Trimmed
    private String companyName;

    private String consumerFormat;

    private String enableDebug;

    @NotBlank
    @Trimmed
    private String connectMode = "OFFLINE";

    private String exactlyPaid;

    @NotBlank
    @Trimmed
    private String acctCcy = "LAK";

    @NotBlank
    @Trimmed
    private String acctType = "DD";

    private String remark;

}

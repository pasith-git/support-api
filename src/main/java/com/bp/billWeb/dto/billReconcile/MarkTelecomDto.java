package com.bp.billWeb.dto.billReconcile;

import com.bp.billWeb.dto.validators.Trimmed;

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
public class MarkTelecomDto {
    @NotBlank
    @Trimmed
    private String providerCode;

    @NotBlank
    @Trimmed
    private String trxNo;
}

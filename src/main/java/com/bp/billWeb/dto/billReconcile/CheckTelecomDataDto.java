package com.bp.billWeb.dto.billReconcile;

import com.bp.billWeb.dto.validators.Trimmed;
import com.bp.billWeb.dto.validators.ValidDateFormat;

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
public class CheckTelecomDataDto {
    @ValidDateFormat(format = "yyyy-MM-dd", allowNull = false)
    private String startDate;
    @ValidDateFormat(format = "yyyy-MM-dd", allowNull = false)
    private String endDate;
    @NotBlank
    @Trimmed
    private String providerCode;

    @NotBlank
    @Trimmed
    private String status;

    @NotBlank
    @Trimmed
    private String type;
}

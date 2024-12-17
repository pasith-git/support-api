package com.pinpype.batman.dto;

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
public class UpdateCurrencyDto {
    @NotBlank
    private String name;

    @NotBlank
    private String code;

    @NotBlank
    private String symbol;

    private Boolean isDeleted = false;

}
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
public class SubscribePlanDto {
    @NotBlank
    private Long planId;

    @NotBlank
    private Long walletId;
    
    private String type;
}

package com.pinpype.batman.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class CreateShopDto {
    @NotNull
    private Long subscriptionTrackingId;

    @NotBlank
    private String name;

    private String description;

    private String address;

    private String phone;

    private String email;

    private String website;

    private String logoImagePath;

    @NotNull
    private Boolean isActive;

}

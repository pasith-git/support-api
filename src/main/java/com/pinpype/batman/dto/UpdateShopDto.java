package com.pinpype.batman.dto;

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
public class UpdateShopDto {
    private Long subscriptionTrackingId;

    private String name;

    private String description;

    private String address;

    private String phone;

    private String email;

    private String website;

    private String logoImagePath;

    private Boolean isActive; 

    private Boolean clearDescription;
    private Boolean clearAddress;
    private Boolean clearPhone;
    private Boolean clearEmail;
    private Boolean clearWebsite;
    private Boolean clearLogoImagePath;
}

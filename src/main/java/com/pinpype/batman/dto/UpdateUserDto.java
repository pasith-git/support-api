package com.pinpype.batman.dto;

import java.util.Set;

import com.pinpype.batman.dto.validators.Trimmed;
import com.pinpype.batman.dto.validators.ValidDateFormat;
import com.pinpype.batman.dto.validators.ValidPassword;
import com.pinpype.batman.helpers.DateHelper;

import java.time.LocalDateTime;
import java.util.HashSet;
import jakarta.validation.constraints.*;
import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class UpdateUserDto {
    @Trimmed
    private String username;

    @Email(message = "Email should be valid")
    private String email;

    @ValidPassword(isNullable = true)
    private String password;

    private Boolean isDeleted;

    private Boolean isActive;

    private Boolean isSuperadmin;

    private Boolean clearIsDeleted = false;

    @Trimmed
    private String fullname;

    private Set<Long> roleIds = new HashSet<Long>();

    private Boolean clearRoles = false;

    private Long subscriptionTrackingId;

    @ValidDateFormat(format = DateHelper.DATE_TIME, allowNull = true)
    private String lastLogin;
    
    private String profileImagePath;

    private Boolean clearProfileImagePath = false;

    private Boolean clearFullname = false;

    private Boolean clearLastLogin = false;

    private Boolean clearEmail = false;

    private Boolean clearSubscriptionTracking = false;

}
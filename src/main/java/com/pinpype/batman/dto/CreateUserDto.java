package com.pinpype.batman.dto;

import java.util.HashSet;
import java.util.Set;

import com.pinpype.batman.dto.validators.Trimmed;
import com.pinpype.batman.dto.validators.ValidDateFormat;
import com.pinpype.batman.dto.validators.ValidPassword;
import com.pinpype.batman.helpers.DateHelper;

import jakarta.validation.constraints.Email;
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
public class CreateUserDto {
    @NotBlank(message = "Username is required")
    @Trimmed
    private String username;

    @Trimmed
    private String fullname;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @ValidPassword
    private String password;

    private Boolean isDeleted = false;

    private Boolean isActive = false;

    private Set<Long> roleIds = new HashSet<Long>();

    @ValidDateFormat(format = DateHelper.DATE_TIME, allowNull = true)
    private String lastLogin;

    @Trimmed
    private String profileImagePath;

    private Long subscriptionTrackingId;

}
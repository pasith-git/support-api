package com.pinpype.batman.dto;

import java.util.Set;

import com.pinpype.batman.dto.validators.Trimmed;
import com.pinpype.batman.dto.validators.ValidPassword;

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

    private Boolean clearEID;

    private Boolean clearFullname;

    private Boolean clearEmail;

    private Boolean isDeleted;

    private Boolean isActive;

    private Boolean isSuperadmin;

    private Boolean clearIsDeleted;

    private String fullname;

    private Set<Long> groupIds = new HashSet<Long>();

    private Boolean clearGroups;

    private Set<Long> roleIds = new HashSet<Long>();

    private Boolean clearRoles;

}
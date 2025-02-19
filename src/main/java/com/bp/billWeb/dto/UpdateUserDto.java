package com.bp.billWeb.dto;

import java.util.HashSet;
import java.util.Set;

import com.bp.billWeb.dto.validators.Trimmed;
import com.bp.billWeb.dto.validators.ValidDateFormat;
import com.bp.billWeb.dto.validators.ValidPassword;
import com.bp.billWeb.helpers.DateHelper;

import jakarta.validation.constraints.Email;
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

    private Boolean isFromBpTeam;

    private Boolean clearIsDeleted = false;

    @Trimmed
    private String phoneNumber;

    private Boolean clearPhoneNumber = false;

    @Trimmed
    private String fullname;

    private Set<Long> roleIds = new HashSet<Long>();

    private Boolean clearRoles = false;

    @ValidDateFormat(format = DateHelper.DATE_TIME, allowNull = true)
    private String lastLogin;

    private String profileImagePath;

    private Boolean clearProfileImagePath = false;

    private Boolean clearFullname = false;

    private Boolean clearLastLogin = false;

    private Boolean clearEmail = false;

    @Trimmed
    private String userId;

    @Trimmed
    private String userLevel;

    @Trimmed
    private String departmentNo;

    @Trimmed
    private String userStatus;

    private Boolean clearUserId = false;

    private Boolean clearUserLevel = false;

    private Boolean clearUserStatus = false;

    private Boolean clearDepartmentNo = false;

    @Trimmed
    private String originalProfileImageName;

    private Boolean clearOriginalProfileImageName = false;

    private Boolean isResetPassword = false;

}
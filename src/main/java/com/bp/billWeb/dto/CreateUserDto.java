package com.bp.billWeb.dto;

import java.util.HashSet;
import java.util.Set;

import com.bp.billWeb.dto.validators.Trimmed;
import com.bp.billWeb.dto.validators.ValidDateFormat;
import com.bp.billWeb.helpers.DateHelper;
import com.bp.billWeb.dto.validators.ValidPassword;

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

    @Email(message = "Email should be valid")
    private String email;

    @Trimmed
    private String userId;

    @Trimmed
    private String userLevel;

    @Trimmed
    private String departmentNo;

    @Trimmed
    private String userStatus;

    @Trimmed
    private String phoneNumber;

    @ValidPassword
    private String password;

    private Boolean isDeleted = false;

    private Boolean isActive = false;

    private Set<Long> roleIds = new HashSet<Long>();

    @ValidDateFormat(format = DateHelper.DATE_TIME, allowNull = true)
    private String lastLogin;

    @Trimmed
    private String profileImagePath;

    @Trimmed
    private String originalProfileImageName;

    private Boolean isFromBpTeam = false;

    private Boolean isResetPassword = false;

}
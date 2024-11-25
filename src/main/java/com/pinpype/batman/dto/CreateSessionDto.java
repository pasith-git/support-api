package com.pinpype.batman.dto;

import java.time.LocalDateTime;

import com.pinpype.batman.dto.validators.ValidDateFormat;
import com.pinpype.batman.helpers.DateHelper;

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
public class CreateSessionDto {

    @NotBlank
    private String authToken;

    @ValidDateFormat(format = DateHelper.DATE_TIME, allowNull = false)
    private String authTokenExpiry;

    @NotBlank
    private String refreshToken;

    @ValidDateFormat(format = DateHelper.DATE_TIME, allowNull = false)
    private String refreshTokenExpiry;

    @NotBlank
    private String ipAddress;

    @NotBlank
    private String userAgent;

    @NotNull
    private Long userId;

    @NotNull
    private Boolean isDeleted = false;

}
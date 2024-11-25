package com.pinpype.batman.dto;

import java.time.LocalDateTime;

import com.pinpype.batman.dto.validators.ValidDateFormat;
import com.pinpype.batman.helpers.DateHelper;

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
public class UpdateSessionDto {
    private String authToken;
    @ValidDateFormat(format = DateHelper.DATE_TIME)
    private String authTokenExpiry;
    private String refreshToken;
    @ValidDateFormat(format = DateHelper.DATE_TIME)
    private String refreshTokenExpiry;
    private String ipAddress;
    private String userAgent;
    private Long userId;
    private Boolean isDeleted;

}
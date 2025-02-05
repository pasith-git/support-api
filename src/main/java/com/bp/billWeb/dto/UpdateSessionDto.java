package com.bp.billWeb.dto;

import com.bp.billWeb.dto.validators.ValidDateFormat;
import com.bp.billWeb.helpers.DateHelper;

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
    private Long roleId;
    private Boolean isDeleted;
}
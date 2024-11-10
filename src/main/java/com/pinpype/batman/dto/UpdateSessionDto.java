package com.pinpype.batman.dto;

import java.time.OffsetDateTime;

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
    private OffsetDateTime authTokenExpiry;
    private String refreshToken;
    private OffsetDateTime refreshTokenExpiry;
    private String ipAddress;
    private String userAgent;
    private Long userId;

}
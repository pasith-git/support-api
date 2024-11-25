package com.pinpype.batman.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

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
@Configuration
public class AppPropertiesConfig {
    @Value("${secret-key.auth-token}")
    private String secretKeyAuthToken;

    @Value("${secret-key.refresh-token}")
    private String secretKeyRefreshToken;

    @Value("${api-prefix}")
    private String apiPrefix;

    @Value("${upload-image-path}")
    private String uploadImagePath;

    @Value("${upload-file-path}")
    private String uploadFilePath;
}

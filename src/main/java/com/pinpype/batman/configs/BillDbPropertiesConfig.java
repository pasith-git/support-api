package com.pinpype.batman.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Configuration
@PropertySource(value = "bp.properties", ignoreResourceNotFound = true)
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BillDbPropertiesConfig {
    @Value("${bp.db.jdbc.url}")
    private String dbJdbcUrl;

    @Value("${bp.db.host}")
    private String dbHost;

    @Value("${bp.db.port}")
    private String dbPort;

    @Value("${bp.db.user}")
    private String dbUser;

    @Value("${bp.db.password}")
    private String dbPassword;

    @Value("${bp.db.name}")
    private String dbName;
}

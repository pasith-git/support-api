package com.bp.billWeb.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Configuration
@PropertySource(value = "classpath:db.properties", ignoreResourceNotFound = true)
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DbPropertiesConfig {

    @Value("${db.jdbc.url}")
    private String dbJdbcUrl;

    @Value("${db.host}")
    private String dbHost;

    @Value("${db.port}")
    private String dbPort;

    @Value("${db.user}")
    private String dbUser;

    @Value("${db.password}")
    private String dbPassword;

    @Value("${db.name}")
    private String dbName;

}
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
    private String jdbcUrl;

    @Value("${db.host}")
    private String host;

    @Value("${db.port}")
    private String port;

    @Value("${db.user}")
    private String user;

    @Value("${db.password}")
    private String password;

    @Value("${db.name}")
    private String name;

}
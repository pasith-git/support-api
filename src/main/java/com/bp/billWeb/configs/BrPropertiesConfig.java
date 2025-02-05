package com.bp.billWeb.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Configuration
@PropertySource(value = "classpath:billRegister.properties", ignoreResourceNotFound = true)
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BrPropertiesConfig {
    @Value("${br.url}")
    private String brUrl;

    @Value("${br.username}")
    private String brUsername;

    @Value("${br.password}")
    private String brPassword;

    private String brToken;

    public void setBrToken(String brToken) {
        this.brToken = brToken;
    }
}
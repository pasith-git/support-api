package com.bp.billWeb.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import com.bp.billWeb.helpers.YamlPropertySourceFactory;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Configuration
@PropertySource(value = "classpath:billPayInternal.yml", ignoreResourceNotFound = true, factory = YamlPropertySourceFactory.class)
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BpiPropertiesConfig {
    @Value("${bpi.token-name}")
    private String bpiTokenName;

    @Value("${bpi.url}")
    private String bpiUrl;

    @Value("${bpi.secret}")
    private String bpiSecret;

    public String getBpiSecret() {
        return this.bpiSecret.replace("?", "€");
    }

    private String bpiToken;

    public void setBpiToken(String bpiToken) {
        this.bpiToken = bpiToken;
    }
}

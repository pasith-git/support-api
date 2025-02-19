package com.bp.billWeb.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Configuration
@PropertySource(value = "classpath:billWeb.properties", ignoreResourceNotFound = true)
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BillWebPropertiesConfig {
    @Value("${bw.defaultPassword}")
    private String bwDefaultPassword;
}

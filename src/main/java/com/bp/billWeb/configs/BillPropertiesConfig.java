package com.bp.billWeb.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Configuration
@PropertySource(value = "classpath:bill.properties", ignoreResourceNotFound = true)
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class BillPropertiesConfig {
    @Value("${brc.url}")
    private String brcUrl;

    @Value("${brc.urlTelecom}")
    private String brcUrlTelecom;

    @Value("${bt.url}")
    private String btUrl;
}

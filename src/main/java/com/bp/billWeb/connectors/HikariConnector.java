package com.bp.billWeb.connectors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

@Configuration
public class HikariConnector {

    @Bean
    @Primary
    public HikariDataSource connect() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mariadb://10.0.4.53:3306/reconsiles");
        config.setUsername("billdb");
        config.setPassword("billdb");

        HikariDataSource ds = new HikariDataSource(config);
        return ds;
    }
}
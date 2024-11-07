package com.pinpype.batman.connectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.pinpype.batman.configs.BillDbPropertiesConfig;
import com.pinpype.batman.configs.DbPropertiesConfig;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

@Configuration
public class HikariConnector {

    @Autowired
    public DbPropertiesConfig dbPropertiesConfig;

    @Autowired
    public BillDbPropertiesConfig billDbPropertiesConfig;

    @Bean
    @Primary
    public HikariDataSource connect() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(dbPropertiesConfig.getDbJdbcUrl());
        config.setUsername(dbPropertiesConfig.getDbUser());
        config.setPassword(dbPropertiesConfig.getDbPassword());
        config.setAutoCommit(false);

        HikariDataSource ds = new HikariDataSource(config);
        return ds;
    }

    @Bean
    @Primary
    public HikariDataSource connectBillDb() {
        HikariConfig config = new HikariConfig();
        System.out.println(billDbPropertiesConfig.getDbJdbcUrl());
        config.setJdbcUrl(billDbPropertiesConfig.getDbJdbcUrl());
        config.setUsername(billDbPropertiesConfig.getDbUser());
        config.setPassword(billDbPropertiesConfig.getDbPassword());
        config.setAutoCommit(false);

        HikariDataSource ds = new HikariDataSource(config);
        return ds;
    }

}
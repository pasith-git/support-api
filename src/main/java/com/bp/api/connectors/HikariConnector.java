package com.bp.api.connectors;

import org.springframework.stereotype.Component;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

@Component
public class HikariConnector {

    /*
     * @Bean
     * 
     * @Primary
     * public HikariDataSource connect() {
     * HikariConfig config = new HikariConfig();
     * config.setMaximumPoolSize(20);
     * config.setValidationTimeout(5000);
     * config.setDriverClassName("org.mariadb.jdbc.Driver");
     * config.setMinimumIdle(5);
     * config.setIdleTimeout(600000);
     * config.setKeepaliveTime(30000);
     * config.setJdbcUrl("jdbc:mariadb://10.1.20.153:3306/billweb");
     * config.setUsername("billdb");
     * config.setPassword("billdb");
     * 
     * HikariDataSource ds = new HikariDataSource(config);
     * return ds;
     * }
     */

    public HikariDataSource connectUatBpdr() {
        HikariConfig config = new HikariConfig();
        config.setMaximumPoolSize(20);
        config.setValidationTimeout(5000);
        config.setMinimumIdle(5);
        config.setDriverClassName("oracle.jdbc.OracleDriver");
        config.setIdleTimeout(600000);
        config.setKeepaliveTime(30000);
        config.setJdbcUrl("jdbc:oracle:thin:@//10.2.17.20:1521/bpdr");
        config.setUsername("billapp");
        config.setPassword("billapp");

        HikariDataSource ds = new HikariDataSource(config);
        return ds;
    }

    public HikariDataSource connectProdBpdr() {
        HikariConfig config = new HikariConfig();
        config.setMaximumPoolSize(20);
        config.setValidationTimeout(5000);
        config.setMinimumIdle(5);
        config.setDriverClassName("oracle.jdbc.OracleDriver");
        config.setIdleTimeout(600000);
        config.setKeepaliveTime(30000);
        config.setJdbcUrl("jdbc:oracle:thin:@//10.0.4.45:1522/bpaydb");
        config.setUsername("bpdb");
        config.setPassword("bpdb");

        HikariDataSource ds = new HikariDataSource(config);
        return ds;
    }

    public HikariDataSource connectBpw() {
        HikariConfig config = new HikariConfig();
        config.setMaximumPoolSize(20);
        config.setValidationTimeout(5000);
        config.setMinimumIdle(5);
        config.setDriverClassName("oracle.jdbc.OracleDriver");
        config.setIdleTimeout(600000);
        config.setKeepaliveTime(30000);
        config.setJdbcUrl("jdbc:oracle:thin:@//10.0.4.46:1522/bpw");
        config.setUsername("bpay_web");
        config.setPassword("BillPayApp158");

        HikariDataSource ds = new HikariDataSource(config);
        return ds;
    }

    public HikariDataSource connectCardBPay() {
        HikariConfig config = new HikariConfig();
        config.setMaximumPoolSize(20);
        config.setValidationTimeout(5000);
        config.setMinimumIdle(5);
        config.setDriverClassName("oracle.jdbc.OracleDriver");
        config.setIdleTimeout(600000);
        config.setKeepaliveTime(30000);
        config.setJdbcUrl("jdbc:oracle:thin:@//192.168.131.160:1521/cardbpay");
        config.setUsername("interconnex");
        config.setPassword("123");

        HikariDataSource ds = new HikariDataSource(config);
        return ds;
    }

    /*
     * public HikariDataSource connectReconcile() {
     * HikariConfig config = new HikariConfig();
     * config.setMaximumPoolSize(20);
     * config.setValidationTimeout(5000);
     * config.setMinimumIdle(5);
     * config.setIdleTimeout(600000);
     * config.setKeepaliveTime(30000);
     * config.setJdbcUrl(String.format("jdbc:mariadb://10.0.4.128:43306/reconsiles")
     * );
     * config.setUsername("pasithvnk_bill");
     * config.setPassword("w7jPX^%Vdah2YBgF");
     * HikariDataSource ds = new HikariDataSource(config);
     * return ds;
     * }
     */

    /*
     * public HikariDataSource connectReconcile() {
     * HikariConfig config = new HikariConfig();
     * config.setMaximumPoolSize(20);
     * config.setValidationTimeout(5000);
     * config.setMinimumIdle(5);
     * config.setIdleTimeout(600000);
     * config.setKeepaliveTime(30000);
     * config.setDriverClassName("org.mariadb.jdbc.Driver");
     * config.setJdbcUrl(String.format("jdbc:mariadb://10.1.20.153:3306/reconsiles")
     * );
     * config.setUsername("billdb");
     * config.setPassword("billdb");
     * HikariDataSource ds = new HikariDataSource(config);
     * return ds;
     * }
     */
}
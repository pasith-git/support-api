package com.pinpype.batman.controllers;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pinpype.batman.builders.ResponseBuilder;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.sql.ScriptSql;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController()
@RequestMapping("${api-prefix}/sql")
public class SqlController {

    @Autowired
    private HikariConnector  hikariConnector;

    @PostMapping("/create-table")
    public ResponseEntity<Map<String, Object>> getAllUsers(HttpServletRequest request, HttpServletResponse response) throws Exception {
        HikariDataSource dataSource = hikariConnector.connect();
        String createTableSQL = ScriptSql.createSubscriptionTracking;

        try (Connection connection = dataSource.getConnection();
                Statement statement = connection.createStatement()) {

            statement.execute(createTableSQL);

        } catch (SQLException e) {
            throw e;
        }

        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                .setTimestamp()
                .setMethod(request.getMethod())
                .setPath(request.getRequestURI())
                .setStatus(HttpStatus.OK)
                .setData("generated sql script successfully")
                .getResponse());
    }
}
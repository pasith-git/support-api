package com.example.demo.controllers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.builders.ResponseBuilder;
import com.example.demo.connectors.HikariConnector;
import com.example.demo.models.Test;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController()
@RequestMapping("${api-prefix}/test")
public class TestController {

    @Autowired
    private HikariConnector hikariConnector;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllUsers(HttpServletRequest request, HttpServletResponse response) {
        HikariDataSource dataSource = hikariConnector.connect();
        String createTableSQL = "CREATE TABLE IF NOT EXISTS my_table (" +
                "id INT PRIMARY KEY, " +
                "name VARCHAR(50), " +
                "created_at TIMESTAMP)";

        try (Connection connection = dataSource.getConnection();
                Statement statement = connection.createStatement()) {

            statement.execute(createTableSQL);

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                .setTimestamp()
                .setMethod(request.getMethod())
                .setPath(request.getRequestURI())
                .setStatus(HttpStatus.OK)
                .setData(null)
                .getResponse());
    }

    @GetMapping("/data")
    public ResponseEntity<Map<String, Object>> getAllTest(HttpServletRequest request, HttpServletResponse response) {
        List<Test> tests = new ArrayList<>();
        HikariDataSource conection = hikariConnector.connect();
        String query = "SELECT mt.id, mt.name FROM my_table mt";

        try (Connection connection = conection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Test test = new Test();
                    Long id = resultSet.getLong("id");
                    String name = resultSet.getString("name");
                    System.out.println(name);
                    test.setId(id);
                    test.setName(name);
                    tests.add(test);
                }
            } catch (Exception e) {
                return null;
            }
            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setData(tests)
                    .getResponse());

        } catch (Exception e) {
            System.out.println(e);
            return null;
        }

    }
}

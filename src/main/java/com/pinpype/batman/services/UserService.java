package com.pinpype.batman.services;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.dto.CreateUserDto;
import com.pinpype.batman.dto.UpdateUserDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.models.User;
import com.zaxxer.hikari.HikariDataSource;

@Service
public class UserService {

    @Autowired
    private HikariConnector hikariConnector;

    public PasswordEncoder passwordEncoder() {
        return new Argon2PasswordEncoder(
                16,
                32,
                4,
                8,
                2);
    }

    public void mapResultSetToUserModel(User user, ResultSet resultSet, String inputPrefix) throws SQLException {
        String prefix = inputPrefix != "" ? inputPrefix : "";
        Long id = resultSet.getLong(String.format("%sid", prefix));
        String username = resultSet.getString(String.format("%susername", prefix));
        String email = resultSet.getString(String.format("%semail", prefix));
        String password = resultSet.getString(String.format("%spassword", prefix));
        Boolean isActive = resultSet.getBoolean(String.format("%sis_active", prefix));
        Boolean isDeleted = resultSet.getBoolean(String.format("%sis_deleted", prefix));
        Timestamp createdAt = resultSet.getTimestamp(String.format("%screated_at", prefix));
        Timestamp updatedAt = resultSet.getTimestamp(String.format("%supdated_at", prefix));
        user.setId(id);
        user.setUsername(username);
        user.setEmail(email);
        user.setIsActive(isActive);
        user.setIsDeleted(isDeleted);
        user.setCreatedAt(DateHelper.convertToOffsetDateTime(createdAt));
        user.setUpdatedAt(DateHelper.convertToOffsetDateTime(updatedAt));
    }

    public List<Map<String, Object>> getUsers() throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();
        HikariDataSource dataSource = hikariConnector.connect();
        String sql = "SELECT * FROM users";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    User item = new User();
                    mapResultSetToUserModel(item, resultSet, "");
                    data.add(item.getDynamicProperties());
                }
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public User getUserById(Long inputId) throws Exception {
        User data = new User();
        HikariDataSource dataSource = hikariConnector.connect();
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, inputId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    mapResultSetToUserModel(data, resultSet, "");
                }
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public User createUser(CreateUserDto inputDto) throws Exception {

        Long activeId = null;

        HikariDataSource dataSource = hikariConnector.connect();

        String sql = "{CALL create_user(?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection connection = dataSource.getConnection();
                CallableStatement callableStatement = connection.prepareCall(sql)) {

            callableStatement.setString(1, inputDto.getUsername());
            callableStatement.setString(2, inputDto.getEmail());
            callableStatement.setString(3, this.passwordEncoder().encode(inputDto.getPassword()));
            callableStatement.setBoolean(4, inputDto.getIsActive() != null ? inputDto.getIsActive() : false);
            callableStatement.setBoolean(5, inputDto.getIsDeleted() != null ? inputDto.getIsDeleted() : false);
            callableStatement.setTimestamp(6, Timestamp.valueOf(OffsetDateTime.now(ZoneOffset.UTC).toLocalDateTime()));
            callableStatement.setTimestamp(7, Timestamp.valueOf(OffsetDateTime.now(ZoneOffset.UTC).toLocalDateTime()));
            callableStatement.registerOutParameter(8, Types.BIGINT);

            callableStatement.execute();

            activeId = callableStatement.getLong(8);

        } catch (Exception e) {
            throw e;
        }

        return this.getUserById(activeId);
    }

    public User updateUser(Long inputId, UpdateUserDto inputDto) throws Exception {

        Long activeId = null;

        HikariDataSource dataSource = hikariConnector.connect();

        String sql = "{CALL update_user(?, ?, ?, ?, ?, ?, ?)}";
        try (Connection connection = dataSource.getConnection();
                CallableStatement callableStatement = connection.prepareCall(sql)) {

            callableStatement.setLong(1, inputId);
            callableStatement.setString(2, inputDto.getUsername());
            callableStatement.setString(3, inputDto.getEmail());
            callableStatement.setString(4, this.passwordEncoder().encode(inputDto.getPassword()));
            callableStatement.setBoolean(5, inputDto.getIsActive() != null ? inputDto.getIsActive() : false);
            callableStatement.setBoolean(6, inputDto.getIsDeleted() != null ? inputDto.getIsDeleted() : false);
            callableStatement.registerOutParameter(7, Types.BIGINT);

            callableStatement.execute();

            activeId = callableStatement.getLong(7);

        } catch (Exception e) {
            throw e;
        }

        User updatedData = this.getUserById(activeId);

        return updatedData;
    }

    public User deleteUser(Long inputId) throws Exception {

        User deletedData = this.getUserById(inputId);

        if (deletedData.getId() == null) {
            throw new HttpException(MessageHelper.NOT_FOUND, HttpStatus.NOT_FOUND);
        }

        HikariDataSource dataSource = hikariConnector.connect();

        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement prepareStatement = connection.prepareStatement(sql)) {

            prepareStatement.setLong(1, inputId);

            prepareStatement.execute();

        } catch (Exception e) {
            throw e;
        }

        return deletedData;
    }
}

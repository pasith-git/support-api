package com.pinpype.batman.services;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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

    public List<Map<String, Object>> getUsers() throws Exception {
        List<Map<String, Object>> users = new ArrayList<>();
        HikariDataSource dataSource = hikariConnector.connect();
        String sql = "SELECT * FROM users";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    User user = new User();
                    Long id = resultSet.getLong("id");
                    String username = resultSet.getString("username");
                    String email = resultSet.getString("email");
                    String password = resultSet.getString("password");
                    Boolean isActive = resultSet.getBoolean("is_active");
                    Boolean isDeleted = resultSet.getBoolean("is_deleted");
                    Timestamp createdAt = resultSet.getTimestamp("created_at");
                    Timestamp updatedAt = resultSet.getTimestamp("updated_at");
                    user.setId(id);
                    user.setUsername(username);
                    user.setEmail(email);
                    user.setIsActive(isActive);
                    user.setIsDeleted(isDeleted);
                    user.setCreatedAt(DateHelper.convertToOffsetDateTime(createdAt));
                    user.setUpdatedAt(DateHelper.convertToOffsetDateTime(updatedAt));
                    users.add(user.getDynamicProperties());
                }
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return users;

    }

    public User getUserById(Long inputId) throws Exception {
        User user = new User();
        HikariDataSource dataSource = hikariConnector.connect();
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, inputId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    Long id = resultSet.getLong("id");
                    String username = resultSet.getString("username");
                    String email = resultSet.getString("email");
                    String password = resultSet.getString("password");
                    Boolean isActive = resultSet.getBoolean("is_active");
                    Boolean isDeleted = resultSet.getBoolean("is_deleted");
                    Timestamp createdAt = resultSet.getTimestamp("created_at");
                    Timestamp updatedAt = resultSet.getTimestamp("updated_at");
                    user.setId(id);
                    user.setUsername(username);
                    user.setEmail(email);
                    user.setIsActive(isActive);
                    user.setIsDeleted(isDeleted);
                    user.setCreatedAt(DateHelper.convertToOffsetDateTime(createdAt));
                    user.setUpdatedAt(DateHelper.convertToOffsetDateTime(updatedAt));
                }
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return user;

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

        return this.getUserById(activeId);
    }

    public User deleteUser(Long inputId) throws Exception {

        User deletedUser = this.getUserById(inputId);

        if(deletedUser.getId() == null){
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

        return deletedUser;
    }
}

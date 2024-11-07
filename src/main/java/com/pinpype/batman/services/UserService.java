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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pinpype.batman.builders.QueryBuilder;
import com.pinpype.batman.builders.QueryStringBuilder;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.dto.CreateUserDto;
import com.pinpype.batman.dto.UpdateUserDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFilterQuery;
import com.pinpype.batman.models.Role;
import com.pinpype.batman.models.User;
import com.zaxxer.hikari.HikariDataSource;

@Service
public class UserService {

    @Autowired
    private HikariConnector hikariConnector;

    @Autowired
    private RoleService roleService;

    @Autowired
    private ObjectMapper objectMapper;

    public PasswordEncoder passwordEncoder() {
        return new Argon2PasswordEncoder(
                16,
                32,
                4,
                8,
                2);
    }

    public void mapResultSetToModel(User model, ResultSet resultSet, String inputPrefix) throws SQLException {
        String prefix = inputPrefix != "" ? inputPrefix : "";
        Long id = resultSet.getLong(String.format("%sid", prefix));
        String username = resultSet.getString(String.format("%susername", prefix));
        String email = resultSet.getString(String.format("%semail", prefix));
        /*
         * String password = resultSet.getString(String.format("%spassword", prefix));
         */
        Boolean isActive = resultSet.getBoolean(String.format("%sis_active", prefix));
        Boolean isDeleted = resultSet.getBoolean(String.format("%sis_deleted", prefix));
        Timestamp createdAt = resultSet.getTimestamp(String.format("%screated_at", prefix));
        Timestamp updatedAt = resultSet.getTimestamp(String.format("%supdated_at", prefix));
        model.setId(id);
        model.setUsername(username);
        model.setEmail(email);
        model.setIsActive(isActive);
        model.setIsDeleted(isDeleted);
        model.setCreatedAt(DateHelper.convertToOffsetDateTime(createdAt));
        model.setUpdatedAt(DateHelper.convertToOffsetDateTime(updatedAt));
    }

    public List< Object> getAll(List<DataFilter> dataFilters, Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields) throws Exception {

        HikariDataSource dataSource = hikariConnector.connect();

        String[] mainColumns = List
                .of(ModelField.userFields)
                .toArray(String[]::new);

        String queryMainColumns = new QueryStringBuilder().setPrefix("u").setColumn(mainColumns)
                .getQueryColumns();

        String[] roleFields = ModelField.roleFields;

        Boolean roleColumns = excludeFields.isPresent() ? !excludeFields.get().contains("roles")
                : includeFields.isPresent() ? includeFields.get().contains("roles") : true;

        String queryRoleColumns = roleColumns ? "'roles', "
                + new QueryStringBuilder().setPrefix("r").setColumn(roleFields).getQueryJoinColumnSafetyAsJsonArray()
                : "";

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = String.join(", ",
                List.of(queryMainColumns, queryRoleColumns).stream()
                        .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

        queryBuilder
                .select(String.format(
                        "JSON_OBJECT(%s)",
                        resultColumns))
                .join("LEFT JOIN user_roles ur ON ur.user_id = u.id")
                .join("LEFT JOIN roles r ON ur.role_id = r.id")
                .groupBy("u.id")
                .from("users u");

        DataFilterQuery dataFilterQuery = new DataFilterQuery();

        dataFilterQuery.filter(dataFilters, queryBuilder);

        List<Object> data = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(queryBuilder.build())) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataFilterQuery.parameterList.entrySet()) {
                Object value = entry.getValue();
                preparedStatement.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Object map = objectMapper.readValue(resultSet.getString(1), Object.class);
                    data.add(map);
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
                    mapResultSetToModel(data, resultSet, "");
                }
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public User createOne(CreateUserDto inputDto) throws Exception {
        Long activeId = null;

        HikariDataSource dataSource = hikariConnector.connect();

        String sql = "{CALL create_user(?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection connection = dataSource.getConnection();
                CallableStatement cs = connection.prepareCall(sql)) {

            cs.setString(1, inputDto.getUsername());
            cs.setString(2, inputDto.getEmail());
            cs.setString(3, this.passwordEncoder().encode(inputDto.getPassword()));
            cs.setBoolean(4, inputDto.getIsActive() != null ? inputDto.getIsActive() : false);
            cs.setBoolean(5, inputDto.getIsDeleted() != null ? inputDto.getIsDeleted() : false);
            cs.setTimestamp(6, Timestamp.valueOf(OffsetDateTime.now(ZoneOffset.UTC).toLocalDateTime()));
            cs.setTimestamp(7, Timestamp.valueOf(OffsetDateTime.now(ZoneOffset.UTC).toLocalDateTime()));
            cs.setString(8,
                    inputDto.getRoleIds().size() > 0
                            ? String.join(", ", inputDto.getRoleIds().stream().map(v -> v.toString()).toList())
                            : null);
            cs.registerOutParameter(9, Types.BIGINT);

            Boolean hasRS = cs.execute();

            activeId = cs.getLong(9);

            try (ResultSet rs = cs.getResultSet()) {
                if (hasRS) {
                    if (rs.next()) {
                        String errorMessage = rs.getString("error_message");
                        if (errorMessage != null) {
                            throw new HttpException(errorMessage, HttpStatus.BAD_REQUEST);
                        }
                    }
                }

            }

        } catch (Exception e) {
            throw e;
        }

        return this.getUserById(activeId);
    }

    public User updateOne(Long inputId, UpdateUserDto inputDto) throws Exception {

        Long activeId = null;

        HikariDataSource dataSource = hikariConnector.connect();

        String sql = "{CALL update_user(?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection connection = dataSource.getConnection();
                CallableStatement cs = connection.prepareCall(sql)) {

            cs.setLong(1, inputId);
            cs.setString(2, inputDto.getUsername());
            cs.setString(3, inputDto.getEmail());
            cs.setString(4,
                    inputDto.getPassword() != null ? this.passwordEncoder().encode(inputDto.getPassword()) : null);
            cs.setBoolean(5, inputDto.getIsActive() != null ? inputDto.getIsActive() : false);
            cs.setBoolean(6, inputDto.getIsDeleted() != null ? inputDto.getIsDeleted() : false);
            cs.setString(7,
                    inputDto.getRoleIds().size() > 0
                            ? String.join(", ", inputDto.getRoleIds().stream().map(v -> v.toString()).toList())
                            : null);
            cs.setBoolean(8, inputDto.getClearRoles() != null ? inputDto.getClearRoles() : false);
            cs.registerOutParameter(9, Types.BIGINT);

            Boolean hasRS = cs.execute();

            activeId = cs.getLong(9);

            try (ResultSet rs = cs.getResultSet()) {
                if (hasRS) {
                    if (rs.next()) {
                        String errorMessage = rs.getString("error_message");
                        if (errorMessage != null) {
                            throw new HttpException(errorMessage, HttpStatus.BAD_REQUEST);
                        }
                    }
                }

            }

        } catch (Exception e) {
            throw e;
        }

        return this.getUserById(activeId);
    }

    public User deleteOne(Long inputId) throws Exception {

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

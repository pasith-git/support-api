package com.pinpype.batman.services;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pinpype.batman.builders.QueryBuilder;
import com.pinpype.batman.builders.QueryStringBuilder;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.dto.CreateUserDto;
import com.pinpype.batman.dto.UpdateUserDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFilterQuery;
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
        String profileImagePath = resultSet.getString(String.format("%sprofile_image_path", prefix));
        Timestamp lastLogin = resultSet.getTimestamp(String.format("%slast_login", prefix));
        Timestamp createdAt = resultSet.getTimestamp(String.format("%screated_at", prefix));
        Timestamp updatedAt = resultSet.getTimestamp(String.format("%supdated_at", prefix));
        model.setId(id);
        model.setUsername(username);
        model.setEmail(email);
        model.setIsActive(isActive);
        model.setIsDeleted(isDeleted);
        model.setLastLogin(DateHelper.convertToOffsetDateTime(lastLogin));
        model.setProfileImagePath(profileImagePath);
        model.setCreatedAt(DateHelper.convertToOffsetDateTime(createdAt));
        model.setUpdatedAt(DateHelper.convertToOffsetDateTime(updatedAt));
    }

    public Long getCount(List<DataFilter> dataFilters) throws Exception {
        HikariDataSource dataSource = hikariConnector.connect();
        QueryBuilder queryBuilder = new QueryBuilder();

        queryBuilder
                .select(String.format(
                        "COUNT(*)"))
                .join("LEFT JOIN user_roles ur ON ur.user_id = u.id")
                .join("LEFT JOIN roles r ON ur.role_id = r.id")
                .groupBy("u.id")
                .from("users u");

        DataFilterQuery dataFilterQuery = new DataFilterQuery();

        dataFilterQuery.filter(dataFilters, queryBuilder);

        Long data = 0L;

        try (Connection connection = dataSource.getConnection();
                PreparedStatement ps = connection.prepareStatement(queryBuilder.build())) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataFilterQuery.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                if (resultSet.next()) {
                    data = resultSet.getLong(1);
                }
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }
        return data;
    }

    public List<Object> getTest() throws Exception {

        HikariDataSource dataSource = hikariConnector.connect();
    
        String sql = "SELECT u.id as u_id, u.email as u_email, r.id as r_id, r.name as r_name, p.id as p_id, p.name as p_name FROM users u "
                + "LEFT JOIN user_roles ur ON ur.user_id = u.id "
                + "LEFT JOIN roles r ON r.id = ur.role_id "
                + "LEFT JOIN role_permissions rp ON rp.role_id = r.id "
                + "LEFT JOIN permissions p ON p.id = rp.permission_id";
    
        List<Object> data = new ArrayList<>();
    
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
    
            try (ResultSet resultSet = ps.executeQuery()) {
                ResultSetMetaData metaData = resultSet.getMetaData();
                int columnCount = metaData.getColumnCount();
    
                Map<Object, Map<String, Object>> userMap = new LinkedHashMap<>();
    
                while (resultSet.next()) {
                    Object userId = resultSet.getObject("u_id");
                    Map<String, Object> user = userMap.getOrDefault(userId, new LinkedHashMap<>());
                    Map<String, Object> role = new LinkedHashMap<>();
                    Map<String, Object> permission = new LinkedHashMap<>();
    
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = metaData.getColumnLabel(i);
                        Object columnValue = resultSet.getObject(i);

                        if (columnName.startsWith("u_")) {
                            user.put(columnName.substring(2), columnValue);
                        }
                    }
    
                    String roleId = resultSet.getString("r_id");
                    if (roleId != null) {
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> roles = (List<Map<String, Object>>) user.getOrDefault("roles", new ArrayList<>());
                        Optional<Map<String, Object>> existingRoleOpt = roles.stream().filter(r -> r.get("id").equals(roleId)).findFirst();
                        if (!existingRoleOpt.isPresent()) {
                            role = new LinkedHashMap<>();
                            role.put("id", roleId);
                            role.put("name", resultSet.getObject("r_name"));
                            for (int i = 1; i <= columnCount; i++) {
                                String columnName = metaData.getColumnLabel(i);
                                Object columnValue = resultSet.getObject(i);
        
                                if (columnName.startsWith("u_")) {
                                    user.put(columnName.substring(2), columnValue);
                                }
                            }
                            roles.add(role);
                            user.put("roles", roles);
                        } else {
                            role = existingRoleOpt.get();
                        }
                    }else{
                        user.put("roles", new ArrayList<>());
                    }
    
    
                    String permissionId = resultSet.getString("p_id");
                    if (permissionId != null && role != null) {
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> permissions = (List<Map<String, Object>>) role.getOrDefault("permissions", new ArrayList<>());
                        boolean permissionExists = permissions.stream().anyMatch(p -> p.get("id").equals(permissionId));
                        if (!permissionExists) {
                            permission = new LinkedHashMap<>();
                            permission.put("id", permissionId);
                            permission.put("name", resultSet.getObject("p_name"));
                            permissions.add(permission);
                            role.put("permissions", permissions);
                        }
                    }else{
                        role.put("permissions", new ArrayList<>()); 
                    }
    
                    userMap.put(userId, user);
                }
    
                data.addAll(userMap.values());
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }
    
        return data;
    }
    

    public List<Object> getAll(List<DataFilter> dataFilters, Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields) throws Exception {

        HikariDataSource dataSource = hikariConnector.connect();

        String[] mainColumns = List
                .of(ModelField.userFields)
                .stream()
                .filter(column -> {
                    if (includeFields.isPresent()) {
                        return includeFields.get().contains(column);
                    } else {
                        if (excludeFields.isPresent()) {
                            return !excludeFields.get().contains(column);
                        } else {
                            return true;
                        }
                    }

                })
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
                PreparedStatement ps = connection.prepareStatement(queryBuilder.build())) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataFilterQuery.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                while (resultSet.next()) {
                    Object item = objectMapper.readValue(resultSet.getString(1), Object.class);
                    data.add(item);
                }
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public User getByUsername(String username) throws Exception {
        User data = new User();
        HikariDataSource dataSource = hikariConnector.connect();
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet resultSet = ps.executeQuery()) {
                if (resultSet.next()) {
                    mapResultSetToModel(data, resultSet, "");
                    String password = resultSet.getString("password");
                    data.setPassword(password);
                }
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public User getById(Long inputId) throws Exception {
        User data = new User();
        HikariDataSource dataSource = hikariConnector.connect();
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, inputId);
            try (ResultSet resultSet = ps.executeQuery()) {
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

        String sql = "{CALL create_user(?, ?, ?, ?, ?, ?, ?)}";
        try (Connection connection = dataSource.getConnection();
                CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setString(1, inputDto.getUsername());
            cs.setString(2, inputDto.getEmail());
            cs.setString(3, this.passwordEncoder().encode(inputDto.getPassword()));
            cs.setBoolean(4, inputDto.getIsActive());
            cs.setBoolean(5, inputDto.getIsDeleted());
            cs.setString(6,
                    inputDto.getRoleIds().size() > 0
                            ? String.join(", ", inputDto.getRoleIds().stream().map(v -> v.toString()).toList())
                            : null);
            cs.registerOutParameter(7, Types.BIGINT);

            Boolean hasRS = cs.execute();

            activeId = cs.getLong(7);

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

        return this.getById(activeId);
    }

    public User updateOne(Long inputId, UpdateUserDto inputDto) throws Exception {

        Long activeId = null;

        HikariDataSource dataSource = hikariConnector.connect();

        String sql = "{CALL update_user(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection connection = dataSource.getConnection();
                CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setLong(1, inputId);
            cs.setString(2, inputDto.getUsername());
            cs.setString(3, inputDto.getEmail());
            cs.setString(4,
                    inputDto.getPassword() != null ? this.passwordEncoder().encode(inputDto.getPassword()) : null);
            cs.setObject(5, inputDto.getIsActive() != null ? inputDto.getIsActive() : null);
            cs.setObject(6, inputDto.getIsDeleted() != null ? inputDto.getIsDeleted() : null);
            cs.setString(7,
                    inputDto.getRoleIds().size() > 0
                            ? String.join(", ", inputDto.getRoleIds().stream().map(v -> v.toString()).toList())
                            : null);
            cs.setBoolean(8, inputDto.getClearRoles() != null ? inputDto.getClearRoles() : false);
            cs.setTimestamp(9,
                    inputDto.getLastLogin() != null ? Timestamp.valueOf(inputDto.getLastLogin().toLocalDateTime())
                            : null);
            cs.setString(10, inputDto.getProfileImagePath());
            cs.setBoolean(11, inputDto.getClearProfileImagePath());
            cs.registerOutParameter(12, Types.BIGINT);

            Boolean hasRS = cs.execute();

            activeId = cs.getLong(12);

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

        return this.getById(activeId);
    }

    public void deleteMany(List<Long> inputIds, Boolean isDeleted) throws Exception {

        HikariDataSource dataSource = hikariConnector.connect();

        String sql = "UPDATE users SET is_deleted = ? WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            for (Long inputId : inputIds) {
                ps.setBoolean(1, isDeleted);
                ps.setLong(2, inputId);
                ps.addBatch();

            }

            ps.executeBatch();

        } catch (Exception e) {
            throw e;
        }
    }

    public void deleteManyForever(List<Long> inputIds) throws Exception {

        HikariDataSource dataSource = hikariConnector.connect();

        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            for (Long inputId : inputIds) {
                ps.setLong(1, inputId);
                ps.addBatch();
            }

            ps.executeBatch();

        } catch (Exception e) {
            throw e;
        }
    }
}

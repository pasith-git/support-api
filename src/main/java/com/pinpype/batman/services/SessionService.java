package com.pinpype.batman.services;

import java.lang.reflect.Type;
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
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.pinpype.batman.builders.QueryBuilder;
import com.pinpype.batman.builders.QueryStringBuilder;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.dto.CreateSessionDto;
import com.pinpype.batman.dto.UpdateSessionDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFilterQuery;
import com.pinpype.batman.models.Role;
import com.pinpype.batman.models.Session;
import com.pinpype.batman.models.User;
import com.zaxxer.hikari.HikariDataSource;

@Service
public class SessionService {

    @Autowired
    private HikariConnector hikariConnector;

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    public void mapResultSetToModel(Session model, ResultSet resultSet, String inputPrefix) throws SQLException {
        String prefix = inputPrefix != "" ? inputPrefix : "";
        Long id = resultSet.getLong(String.format("%sid", prefix));
        String authToken = resultSet.getString(String.format("%sauth_token", prefix));
        Timestamp authTokenExpiry = resultSet.getTimestamp(String.format("%sauth_token_expiry", prefix));
        String refreshToken = resultSet.getString(String.format("%srefresh_token", prefix));
        Timestamp refreshTokenExpiry = resultSet.getTimestamp(String.format("%srefresh_token_expiry", prefix));
        String ipAddress = resultSet.getString(String.format("%sip_address", prefix));
        String userAgent = resultSet.getString(String.format("%suser_agent", prefix));
        Long userId = resultSet.getLong(String.format("%suser_id", prefix));
        Timestamp createdAt = resultSet.getTimestamp(String.format("%screated_at", prefix));
        Timestamp updatedAt = resultSet.getTimestamp(String.format("%supdated_at", prefix));

        model.setId(id);
        model.setAuthToken(authToken);
        model.setAuthTokenExpiry(DateHelper.convertToOffsetDateTime(authTokenExpiry));
        model.setRefreshToken(refreshToken);
        model.setRefreshTokenExpiry(DateHelper.convertToOffsetDateTime(refreshTokenExpiry));
        model.setIpAddress(ipAddress);
        model.setUserAgent(userAgent);
        model.setUserId(userId);
        model.setCreatedAt(DateHelper.convertToOffsetDateTime(createdAt));
        model.setUpdatedAt(DateHelper.convertToOffsetDateTime(updatedAt));
    }

    public Long getCount(List<DataFilter> dataFilters) throws Exception {
        HikariDataSource dataSource = hikariConnector.connect();
        QueryBuilder queryBuilder = new QueryBuilder();

        queryBuilder
                .select(String.format(
                        "COUNT(*)"))
                .groupBy("r.id")
                .from("sessions r");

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

    public List<Map<String, Object>> getAll(List<DataFilter> dataFilters) throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();
        HikariDataSource dataSource = hikariConnector.connect();

        String[] mainColumns = List
                .of(ModelField.sessionFields)
                .toArray(String[]::new);

        String queryMainColumns = new QueryStringBuilder().setPrefix("r").setColumn(mainColumns)
                .getQueryColumns();

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = String.join(", ",
                List.of(queryMainColumns).stream()
                        .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

        queryBuilder
                .select(String.format(
                        "%s",
                        resultColumns))
                .from("sessions r");

        DataFilterQuery dataFilterQuery = new DataFilterQuery();

        dataFilterQuery.filter(dataFilters, queryBuilder);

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
                    Session item = new Session();
                    mapResultSetToModel(item, resultSet, "r.");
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

    public Session getById(Long inputId) throws Exception {
        Session data = new Session();
        HikariDataSource dataSource = hikariConnector.connect();
        String sql = "SELECT * FROM sessions WHERE id = ?";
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

    public Session getByRefreshToken(String refreshToken) throws Exception {
        Session sessionData = new Session();
        HikariDataSource dataSource = hikariConnector.connect();
        String sessionSql = "SELECT * FROM sessions WHERE refresh_token = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement sp = connection.prepareStatement(sessionSql)) {
            sp.setString(1, refreshToken);
            try (ResultSet resultSet = sp.executeQuery()) {
                if (resultSet.next()) {
                    mapResultSetToModel(sessionData , resultSet, "");
                }
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return sessionData;

    }

    public Session getByAuthToken(String authToken) throws Exception {
        Session sessionData = new Session();
        User userData = new User();
        HikariDataSource dataSource = hikariConnector.connect();
        String sessionSql = "SELECT * FROM sessions WHERE auth_token = ?";
        String userSql = "SELECT u.*, r.* " +
                "FROM users u " +
                "LEFT JOIN user_roles ur ON u.id = ur.user_id " +
                "LEFT JOIN roles r ON ur.role_id = r.id AND r.is_deleted is FALSE " +
                "WHERE u.id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement sp = connection.prepareStatement(sessionSql);
                PreparedStatement up = connection.prepareStatement(userSql);) {
            sp.setString(1, authToken);
            try (ResultSet resultSet = sp.executeQuery()) {
                if (resultSet.next()) {
                    mapResultSetToModel(sessionData , resultSet, "");
                }
            } catch (Exception e) {
                throw e;
            }
            if(sessionData.getId() != null){
                up.setLong(1, sessionData.getUserId());
                try (ResultSet resultSet = up.executeQuery()) {
                    Set<Role> roles = new HashSet<>();
                    while (resultSet.next()) {
                        Role role = new Role();
                        this.userService.mapResultSetToModel(userData, resultSet, "u.");
                        this.roleService.mapResultSetToModel(role, resultSet, "r.");
                        roles.add(role);
                    }
                    userData.setRoles(roles);
                    sessionData.setUser(userData);
                } catch (Exception e) {
                    throw e;
                }
            }
        } catch (Exception e) {
            throw e;
        }

        return sessionData;

    }

    public Session getByUserAgent(Long userId, String clientIpAddress, String userAgentName) throws Exception {
        Session data = new Session();
        HikariDataSource dataSource = hikariConnector.connect();
        String sql = "SELECT * FROM sessions WHERE user_id = ? AND ip_address = ? AND user_agent = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, clientIpAddress);
            ps.setString(3, userAgentName);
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

    public Session createOne(CreateSessionDto inputDto) throws Exception {
        Long activeId = null;

        HikariDataSource dataSource = hikariConnector.connect();

        String sql = "{CALL create_session(?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection connection = dataSource.getConnection();
                CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setString(1, inputDto.getAuthToken());
            cs.setTimestamp(2,
                    inputDto.getAuthTokenExpiry() != null
                            ? Timestamp.valueOf(inputDto.getAuthTokenExpiry().withOffsetSameInstant(ZoneOffset.UTC)
                                    .toLocalDateTime())
                            : null);
            cs.setString(3, inputDto.getRefreshToken());
            cs.setTimestamp(4,
                    inputDto.getRefreshTokenExpiry() != null
                            ? Timestamp.valueOf(inputDto.getRefreshTokenExpiry().withOffsetSameInstant(ZoneOffset.UTC)
                                    .toLocalDateTime())
                            : null);
            cs.setString(5, inputDto.getIpAddress());
            cs.setString(6, inputDto.getUserAgent());
            cs.setLong(7, inputDto.getUserId());
            cs.registerOutParameter(8, Types.BIGINT);

            Boolean hasRS = cs.execute();

            activeId = cs.getLong(8);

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

    public Session updateOne(Long inputId, UpdateSessionDto inputDto) throws Exception {

        Long activeId = null;

        HikariDataSource dataSource = hikariConnector.connect();

        String sql = "{CALL update_session(?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection connection = dataSource.getConnection();
                CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setLong(1, inputId);
            cs.setString(2, inputDto.getAuthToken());
            cs.setTimestamp(3,
                    inputDto.getAuthTokenExpiry() != null
                            ? Timestamp.valueOf(inputDto.getAuthTokenExpiry().withOffsetSameInstant(ZoneOffset.UTC)
                                    .toLocalDateTime())
                            : null);
            cs.setString(4, inputDto.getRefreshToken());
            cs.setTimestamp(5,
                    inputDto.getRefreshTokenExpiry() != null
                            ? Timestamp.valueOf(inputDto.getRefreshTokenExpiry().withOffsetSameInstant(ZoneOffset.UTC)
                                    .toLocalDateTime())
                            : null);
            cs.setString(6, inputDto.getIpAddress());
            cs.setString(7, inputDto.getUserAgent());
            cs.setObject(8, inputDto.getUserId());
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

        return this.getById(activeId);
    }

    public void updateByRefreshToken(String inputRefreshToken, UpdateSessionDto inputDto) throws Exception {

        Long activeId = null;

        HikariDataSource dataSource = hikariConnector.connect();

        String sql = "UPDATE sessions SET auth_token = ?, auth_token_expiry = ? WHERE refresh_token = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, inputDto.getAuthToken());
            ps.setTimestamp(2,
                    inputDto.getAuthTokenExpiry() != null
                            ? Timestamp.valueOf(inputDto.getAuthTokenExpiry().withOffsetSameInstant(ZoneOffset.UTC)
                                    .toLocalDateTime())
                            : null);
            ps.setString(3, inputRefreshToken);
            activeId = (long) ps.executeUpdate();

            System.out.println(activeId);

        } catch (Exception e) {
            throw e;
        }
    }

    public void deleteOneForever(Long inputId) throws Exception {

        HikariDataSource dataSource = hikariConnector.connect();

        String sql = "DELETE FROM sessions WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement prepareStatement = connection.prepareStatement(sql)) {

            prepareStatement.setLong(1, inputId);

            prepareStatement.execute();

        } catch (Exception e) {
            throw e;
        }

    }

    public void deleteOneByAuthToken(String authToken) throws Exception {

        HikariDataSource dataSource = hikariConnector.connect();

        String sql = "DELETE FROM sessions WHERE auth_token = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement prepareStatement = connection.prepareStatement(sql)) {

            prepareStatement.setString(1, authToken);

            prepareStatement.execute();

        } catch (Exception e) {
            System.out.println(e);
            throw e;
        }
    }
}

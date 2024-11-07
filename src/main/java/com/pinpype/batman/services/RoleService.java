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
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.pinpype.batman.builders.QueryBuilder;
import com.pinpype.batman.builders.QueryStringBuilder;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.dto.CreateRoleDto;
import com.pinpype.batman.dto.UpdateRoleDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFilterQuery;
import com.pinpype.batman.models.CoreRequest;
import com.pinpype.batman.models.Role;
import com.zaxxer.hikari.HikariDataSource;

@Service
public class RoleService {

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

    public void mapResultSetToModel(Role model, ResultSet resultSet, String inputPrefix) throws SQLException {
        String prefix = inputPrefix != "" ? inputPrefix : "";
        Long id = resultSet.getLong(String.format("%sid", prefix));
        String name = resultSet.getString(String.format("%sname", prefix));
        String description = resultSet.getString(String.format("%sdescription", prefix));
        Boolean isDeleted = resultSet.getBoolean(String.format("%sis_deleted", prefix));
        Timestamp createdAt = resultSet.getTimestamp(String.format("%screated_at", prefix));
        Timestamp updatedAt = resultSet.getTimestamp(String.format("%supdated_at", prefix));
        model.setId(id);
        model.setName(name);
        model.setDescription(description);
        model.setIsDeleted(isDeleted);
        model.setCreatedAt(DateHelper.convertToOffsetDateTime(createdAt));
        model.setUpdatedAt(DateHelper.convertToOffsetDateTime(updatedAt));
    }

    public List<Map<String, Object>> getAll(List<DataFilter> dataFilters) throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();
        HikariDataSource dataSource = hikariConnector.connect();

        String[] mainColumns = List
                .of(ModelField.roleFields)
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
                .from("roles r");

        DataFilterQuery dataFilterQuery = new DataFilterQuery();

        dataFilterQuery.filter(dataFilters, queryBuilder);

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
                    Role item = new Role();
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

    public Role getById(Long inputId) throws Exception {
        Role data = new Role();
        HikariDataSource dataSource = hikariConnector.connect();
        String sql = "SELECT * FROM roles WHERE id = ?";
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

    public Role createOne(CreateRoleDto inputDto) throws Exception {
        Long activeId = null;

        HikariDataSource dataSource = hikariConnector.connect();

        String sql = "{CALL create_role(?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection connection = dataSource.getConnection();
                CallableStatement cs = connection.prepareCall(sql)) {

            cs.setString(1, inputDto.getName());
            cs.setString(2, inputDto.getDescription());
            cs.setBoolean(3, inputDto.getIsDeleted() != null ? inputDto.getIsDeleted() : false);
            cs.setTimestamp(4, Timestamp.valueOf(OffsetDateTime.now(ZoneOffset.UTC).toLocalDateTime()));
            cs.setTimestamp(5, Timestamp.valueOf(OffsetDateTime.now(ZoneOffset.UTC).toLocalDateTime()));
            cs.registerOutParameter(6, Types.BIGINT);

            Boolean hasRS = cs.execute();

            activeId = cs.getLong(6);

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

    public Role updateOne(Long inputId, UpdateRoleDto inputDto) throws Exception {

        Long activeId = null;

        HikariDataSource dataSource = hikariConnector.connect();

        String sql = "{CALL update_role(?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection connection = dataSource.getConnection();
                CallableStatement cs = connection.prepareCall(sql)) {

            cs.setLong(1, inputId);
            cs.setString(2, inputDto.getName());
            cs.setString(3, inputDto.getDescription());
            cs.setBoolean(4, inputDto.getIsDeleted() != null ? inputDto.getIsDeleted() : false);
            cs.registerOutParameter(5, Types.BIGINT);

            Boolean hasRS = cs.execute();

            activeId = cs.getLong(5);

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

    public Role deleteOne(Long inputId) throws Exception {

        Role deletedData = this.getById(inputId);

        if (deletedData.getId() == null) {
            throw new HttpException(MessageHelper.NOT_FOUND, HttpStatus.NOT_FOUND);
        }

        HikariDataSource dataSource = hikariConnector.connect();

        String sql = "DELETE FROM roles WHERE id = ?";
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

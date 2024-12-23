package com.pinpype.batman.services;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pinpype.batman.builders.QueryBuilder;
import com.pinpype.batman.builders.QueryStringBuilder;
import com.pinpype.batman.dto.CreateUserDto;
import com.pinpype.batman.dto.UpdateUserDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataQueryFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;

@Service
public class UserService {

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

    public List<Map<String, Object>> getAll(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields) throws Exception {

        String[] mainColumns = List
                .of(ModelField.userFields)
                .stream()
                .filter(column -> {
                    if (includeFields.isPresent() && includeFields.get().size() > 0) {
                        return includeFields.get().contains(column);
                    } else {
                        if (excludeFields.isPresent() && excludeFields.get().size() > 0) {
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

        String[] shopFields = ModelField.shopFields;

        Boolean shopColumns = excludeFields.isPresent() ? !excludeFields.get().contains("shops")
                : includeFields.isPresent() ? includeFields.get().contains("shops") : true;

        String queryShopColumns = shopColumns ? "'shops', "
                + new QueryStringBuilder().setPrefix("s").setColumn(shopFields).getQueryJoinColumnSafetyAsJsonArray()
                : "";

        String[] subscriptionTrackingFields = ModelField.subscriptionTrackingFields;

        Boolean subscriptionTrackingColumns = excludeFields.isPresent()
                ? !excludeFields.get().contains("subscription_trackings")
                : includeFields.isPresent() ? includeFields.get().contains("subscription_trackings") : true;

        QueryStringBuilder querySubscriptionTrackingColumnsStringBuilder = new QueryStringBuilder()
                .setPrefix("st2")
                .setColumn(subscriptionTrackingFields);

        String resultSubscriptionTrackingColumns = String.join(", ",
                List.of(querySubscriptionTrackingColumnsStringBuilder.getQueryColumns(), queryShopColumns)
                        .stream()
                        .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

        QueryBuilder querySubscriptionTrackingBuilder = new QueryBuilder();

        querySubscriptionTrackingBuilder
                .select(String.format(
                        "JSON_ARRAYAGG(JSON_OBJECT(%s))",
                        resultSubscriptionTrackingColumns))
                .join("LEFT JOIN shops s2 ON s2.subscription_tracking_id = st2.id")
                .where("st2.id = st.id")
                .from("subscription_trackings st2");

        String querySubscriptionTrackingColumns = subscriptionTrackingColumns ? "'subscription_trackings', "
                + (queryShopColumns != ""
                        ? new QueryStringBuilder().setPrefix("st").setColumn(subscriptionTrackingFields)
                                .getQueryJoinColumnSafetyAsNestedJson(querySubscriptionTrackingBuilder.build())
                        : new QueryStringBuilder().setPrefix("st").setColumn(subscriptionTrackingFields)
                                .getQueryJoinColumnSafetyAsJsonArray())

                : "";

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = String.join(", ",
                List.of(queryMainColumns, queryRoleColumns, querySubscriptionTrackingColumns).stream()
                        .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

        queryBuilder
                .select(String.format(
                        "JSON_OBJECT(%s)",
                        resultColumns))
                .join("LEFT JOIN user_roles ur ON ur.user_id = u.id")
                .join("LEFT JOIN roles r ON ur.role_id = r.id")
                .join("LEFT JOIN subscription_trackings st ON st.user_id = u.id")
                .join("LEFT JOIN shops s ON s.subscription_tracking_id = st.id")
                .groupBy("u.id")
                .from("users u");

        DataQueryFilter dataQueryFilter = new DataQueryFilter();

        dataQueryFilter.filter(dataFilters, queryBuilder);

        List<Map<String, Object>> data = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(queryBuilder.build())) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataQueryFilter.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                while (resultSet.next()) {
                    Map<String, Object> item = objectMapper.readValue(resultSet.getString(1),
                            new TypeReference<Map<String, Object>>() {

                            });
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

    public Long getCount(Connection connection, List<DataFilter> dataFilters) throws Exception {

        dataFilters.removeIf(
                v -> v.getDataTypeFilter() == DataTypeFilter.LIMIT || v.getDataTypeFilter() == DataTypeFilter.OFFSET);

        QueryBuilder queryBuilder = new QueryBuilder();

        queryBuilder
                .select(String.format(
                        "COUNT(DISTINCT u.id)"))
                .join("LEFT JOIN user_roles ur ON ur.user_id = u.id")
                .join("LEFT JOIN roles r ON ur.role_id = r.id")
                .join("LEFT JOIN subscription_trackings st ON st.user_id = u.id")
                .join("LEFT JOIN shops s ON s.subscription_tracking_id = st.id")
                .from("users u");

        DataQueryFilter dataQueryFilter = new DataQueryFilter();

        dataQueryFilter.filter(dataFilters, queryBuilder);

        Long data = 0L;

        try (PreparedStatement ps = connection.prepareStatement(queryBuilder.build())) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataQueryFilter.parameterList.entrySet()) {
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

    public Map<String, Object> createOne(Connection connection, CreateUserDto inputDto) throws Exception {
        Long activeId = null;

        String sql = String.format("{CALL create_user(%s)}", IntStream.range(0, 11)
                .mapToObj(i -> "?").collect(Collectors.joining(",")));
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setObject(1, inputDto.getFullname());
            cs.setObject(2, inputDto.getUsername());
            cs.setObject(3, inputDto.getEmail());
            cs.setObject(4, this.passwordEncoder().encode(inputDto.getPassword()));
            cs.setObject(5, inputDto.getIsActive());
            cs.setObject(6, inputDto.getIsDeleted());
            cs.setObject(7,
                    inputDto.getRoleIds().size() > 0
                            ? String.join(", ", inputDto.getRoleIds().stream().map(v -> v.toString()).toList())
                            : null);
            cs.setObject(8, inputDto.getProfileImagePath());
            cs.setObject(9, inputDto.getLastLogin() != null
                    ? Timestamp.valueOf(DateHelper
                            .convertStringToLocalDateTime(inputDto.getLastLogin(), DateHelper.DATE_TIME))
                    : null);
            cs.setObject(10, inputDto.getSubscriptionTrackingId());
            cs.registerOutParameter(11, Types.BIGINT);

            Boolean hasRS = cs.execute();

            activeId = cs.getLong(11);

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

        List<DataFilter> dataFilters = new ArrayList<DataFilter>();

        dataFilters.add(new DataFilter("feid", "u.id",
                DataTypeFilter.FILTER,
                DataOperatorTypeFilter.EQUAL,
                DataFormatTypeFilter.STRING, Optional.of(activeId)));

        List<Map<String, Object>> data = this.getAll(connection, dataFilters, Optional.of(List.of()),
                Optional.of(List.of("password")));

        return data.size() > 0 ? data.get(0) : null;
    }

    public Map<String, Object> updateOne(Connection connection, Long inputId, UpdateUserDto inputDto) throws Exception {

        Long activeId = null;

        String sql = String.format("{CALL update_user(%s)}", IntStream.range(0, 18)
                .mapToObj(i -> "?").collect(Collectors.joining(",")));
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setObject(1, inputId);
            cs.setObject(2, inputDto.getFullname());
            cs.setObject(3, inputDto.getUsername());
            cs.setObject(4, inputDto.getEmail());
            cs.setObject(5,
                    inputDto.getPassword() != null ? this.passwordEncoder().encode(inputDto.getPassword()) : null);
            cs.setObject(6, inputDto.getIsActive());
            cs.setObject(7, inputDto.getIsDeleted());
            cs.setObject(8,
                    inputDto.getRoleIds().size() > 0
                            ? String.join(", ", inputDto.getRoleIds().stream().map(v -> v.toString()).toList())
                            : null);
            cs.setObject(9,
                    inputDto.getLastLogin() != null
                            ? Timestamp.valueOf(DateHelper
                                    .convertStringToLocalDateTime(inputDto.getLastLogin(), DateHelper.DATE_TIME))
                            : null);
            cs.setObject(10, inputDto.getProfileImagePath());
            cs.setObject(11, inputDto.getClearRoles());
            cs.setObject(12, inputDto.getClearProfileImagePath());
            cs.setObject(13, inputDto.getClearFullname());
            cs.setObject(14, inputDto.getClearEmail());
            cs.setObject(15, inputDto.getClearLastLogin());
            cs.setObject(16, inputDto.getSubscriptionTrackingId());
            cs.setObject(17, inputDto.getClearSubscriptionTracking());
            cs.registerOutParameter(18, Types.BIGINT);

            Boolean hasRS = cs.execute();

            activeId = cs.getLong(18);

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

        List<DataFilter> dataFilters = new ArrayList<DataFilter>();

        dataFilters.add(new DataFilter("feid", "u.id",
                DataTypeFilter.FILTER,
                DataOperatorTypeFilter.EQUAL,
                DataFormatTypeFilter.STRING, Optional.of(activeId)));

        List<Map<String, Object>> data = this.getAll(connection, dataFilters, Optional.of(List.of()),
                Optional.of(List.of("password")));

        return data.size() > 0 ? data.get(0) : null;
    }

    public void deleteMany(Connection connection, List<Long> inputIds, Boolean isDeleted) throws Exception {

        String sql = "UPDATE users SET is_deleted = ? WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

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

    public void deleteManyForever(Connection connection, List<Long> inputIds) throws Exception {

        String sql = "DELETE FROM users WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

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

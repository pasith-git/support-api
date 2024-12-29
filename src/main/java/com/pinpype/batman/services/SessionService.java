package com.pinpype.batman.services;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pinpype.batman.builders.QueryBuilder;
import com.pinpype.batman.builders.QueryStringBuilder;
import com.pinpype.batman.dto.CreateSessionDto;
import com.pinpype.batman.dto.UpdateSessionDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataQueryFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;

@Service
public class SessionService {

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private ObjectMapper objectMapper;

    public List<Map<String, Object>> getAll(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields) throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();

        String[] mainColumns = List
                .of(ModelField.sessionFields)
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

        String[] userFields = ModelField.userFields;

        List<String> list = new ArrayList<>(Arrays.asList(userFields));
        list.removeIf(s -> s.equals("password"));
        userFields = list.toArray(new String[0]);

        String[] roleColums = ModelField.roleFields;

        Boolean userFieldExists = excludeFields.isPresent()
                ? !excludeFields.get().contains("user")
                : includeFields.isPresent() ? includeFields.get().contains("user") : true;

        Boolean roleFieldExists = excludeFields.isPresent()
                ? !excludeFields.get().contains("roles")
                : includeFields.isPresent() ? includeFields.get().contains("roles") : true;

        String queryMainColumns = new QueryStringBuilder().setPrefix("s").setColumn(mainColumns)
                .getQueryColumns();

        String queryRoleColumns = roleFieldExists ? "'roles', "
                + new QueryStringBuilder().setPrefix("r").setColumn(roleColums)
                        .getQueryJoinColumnSafetyAsJsonArray()
                : "";

        String[] subscriptionTrackingFields = ModelField.subscriptionTrackingFields;

        Boolean subscriptionTrackingColumns = excludeFields.isPresent()
                ? !excludeFields.get().contains("subscription_trackings")
                : includeFields.isPresent() ? includeFields.get().contains("subscription_trackings") : true;

        String[] shopFields = ModelField.shopFields;

        Boolean shopColumns = excludeFields.isPresent() ? !excludeFields.get().contains("shops")
                : includeFields.isPresent() ? includeFields.get().contains("shops") : true;

        String queryShopColumns = shopColumns ? "'shops', "
                + new QueryStringBuilder().setPrefix("sh").setColumn(shopFields).getQueryJoinColumnSafetyAsJsonArray()
                : "";

        String[] subscriptionPaymentFields = ModelField.subscriptionPaymentFields;

        Boolean subscriptionPaymentColumns = excludeFields.isPresent()
                ? !excludeFields.get().contains("subscription_payment")
                : includeFields.isPresent() ? includeFields.get().contains("subscription_payment") : true;

        String querySubscriptionPaymentColumns = subscriptionPaymentColumns ? "'subscription_payment', "
                + new QueryStringBuilder().setPrefix("spm2").setColumn(subscriptionPaymentFields)
                        .getQueryJoinColumnSafetyAsJson()
                : "";

        QueryStringBuilder querySubscriptionTrackingColumnsStringBuilder = new QueryStringBuilder()
                .setPrefix("st2")
                .setColumn(subscriptionTrackingFields);

        String resultSubscriptionTrackingColumns = String.join(", ",
                List.of(querySubscriptionTrackingColumnsStringBuilder.getQueryColumns(), queryShopColumns,
                        querySubscriptionPaymentColumns)
                        .stream()
                        .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

        QueryBuilder querySubscriptionTrackingBuilder = new QueryBuilder();

        querySubscriptionTrackingBuilder
                .select(String.format(
                        "JSON_ARRAYAGG(JSON_OBJECT(%s))",
                        resultSubscriptionTrackingColumns))
                .join("LEFT JOIN shops sh2 ON sh2.subscription_tracking_id = st2.id")
                .join("LEFT JOIN subscription_payments spm2 ON spm2.id = st2.subscription_payment_id")
                .where("st2.id = st.id")
                .from("subscription_trackings st2");

        String querySubscriptionTrackingColumns = subscriptionTrackingColumns ? "'subscription_trackings', "
                + (queryShopColumns != ""
                        ? new QueryStringBuilder().setPrefix("st").setColumn(subscriptionTrackingFields)
                                .getQueryJoinColumnSafetyAsNestedJson(querySubscriptionTrackingBuilder.build())
                        : new QueryStringBuilder().setPrefix("st").setColumn(subscriptionTrackingFields)
                                .getQueryJoinColumnSafetyAsJsonArray())

                : "";

        String resultNestedUserColumns = String.join(", ",
                List.of(queryRoleColumns, querySubscriptionTrackingColumns)
                        .stream()
                        .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

        String queryUserColumns = userFieldExists ? "'user', "
                + new QueryStringBuilder().setPrefix("u").setColumn(userFields)
                        .getQueryJoinColumnSafetyAsJson(resultNestedUserColumns)

                : "";

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = String.join(", ",
                List.of(queryMainColumns, queryUserColumns).stream()
                        .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

        queryBuilder
                .select(String.format(
                        "JSON_OBJECT(%s)",
                        resultColumns))
                .join("LEFT JOIN users u ON u.id = s.user_id")
                .join("LEFT JOIN user_roles ur ON ur.user_id = u.id")
                .join("LEFT JOIN roles r ON ur.role_id = r.id")
                .join("LEFT JOIN subscription_trackings st ON st.user_id = u.id")
                .join("LEFT JOIN shops sh ON sh.subscription_tracking_id = st.id")
                .join("LEFT JOIN subscription_payments spm ON spm.id = st.subscription_payment_id")
                .groupBy("s.id")
                .from("sessions s");

        DataQueryFilter dataQueryFilter = new DataQueryFilter();

        dataQueryFilter.filter(dataFilters, queryBuilder);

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
                        "COUNT(DISTINCT s.id)"))
                .join("LEFT JOIN users u ON u.id = s.user_id")
                .join("LEFT JOIN user_roles ur ON ur.user_id = u.id")
                .join("LEFT JOIN roles r ON ur.role_id = r.id")
                .join("LEFT JOIN subscription_trackings st ON st.user_id = u.id")
                .join("LEFT JOIN shops sh ON sh.subscription_tracking_id = st.id")
                .join("LEFT JOIN subscription_payments spm ON spm.id = st.subscription_payment_id")
                .from("sessions s");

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

    public Map<String, Object> createOne(Connection connection, CreateSessionDto inputDto) throws Exception {
        Long activeId = null;

        String sql = "{CALL create_session(?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setObject(1, inputDto.getAuthToken());
            cs.setObject(2,
                    inputDto.getAuthTokenExpiry() != null
                            ? Timestamp.valueOf(DateHelper
                                    .convertStringToLocalDateTime(inputDto.getAuthTokenExpiry(), DateHelper.DATE_TIME))
                            : null);
            cs.setObject(3, inputDto.getRefreshToken());
            cs.setObject(4,
                    inputDto.getRefreshTokenExpiry() != null
                            ? Timestamp.valueOf(DateHelper
                                    .convertStringToLocalDateTime(inputDto.getRefreshTokenExpiry(),
                                            DateHelper.DATE_TIME))
                            : null);
            cs.setObject(5, inputDto.getUserAgent());
            cs.setObject(6, inputDto.getIpAddress());
            cs.setObject(7, inputDto.getUserId());
            cs.setObject(8, inputDto.getIsDeleted());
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

        List<DataFilter> dataFilters = new ArrayList<DataFilter>();

        dataFilters.add(new DataFilter("feid", "s.id",
                DataTypeFilter.FILTER,
                DataOperatorTypeFilter.EQUAL,
                DataFormatTypeFilter.STRING, Optional.of(activeId)));

        List<Map<String, Object>> data = this.getAll(connection, dataFilters, Optional.of(List.of()),
                Optional.of(List.of()));

        return data.size() > 0 ? data.get(0) : null;
    }

    public Map<String, Object> updateOne(Connection connection, Long inputId, UpdateSessionDto inputDto)
            throws Exception {

        Long activeId = null;

        String sql = "{CALL update_session(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setObject(1, inputId);
            cs.setObject(2, inputDto.getAuthToken());
            cs.setObject(3,
                    inputDto.getAuthTokenExpiry() != null
                            ? Timestamp.valueOf(DateHelper
                                    .convertStringToLocalDateTime(inputDto.getAuthTokenExpiry(), DateHelper.DATE_TIME))
                            : null);
            cs.setObject(4, inputDto.getRefreshToken());
            cs.setObject(5,
                    inputDto.getRefreshTokenExpiry() != null
                            ? Timestamp.valueOf(DateHelper
                                    .convertStringToLocalDateTime(inputDto.getRefreshTokenExpiry(),
                                            DateHelper.DATE_TIME))
                            : null);
            cs.setObject(6, inputDto.getIpAddress());
            cs.setObject(7, inputDto.getUserAgent());
            cs.setObject(8, inputDto.getUserId());
            cs.setObject(9, inputDto.getIsDeleted());
            cs.registerOutParameter(10, Types.BIGINT);

            Boolean hasRS = cs.execute();

            activeId = cs.getLong(10);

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

        dataFilters.add(new DataFilter("feid", "s.id",
                DataTypeFilter.FILTER,
                DataOperatorTypeFilter.EQUAL,
                DataFormatTypeFilter.STRING, Optional.of(activeId)));

        List<Map<String, Object>> data = this.getAll(connection, dataFilters, Optional.of(List.of()),
                Optional.of(List.of()));

        return data.size() > 0 ? data.get(0) : null;
    }

    public void deleteMany(Connection connection, List<Long> inputIds) throws Exception {

        String sql = "UPDATE sessions SET is_deleted = ? WHERE id = ?";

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

    public void deleteManyForever(Connection connection, List<Long> inputIds) throws Exception {

        String sql = "DELETE FROM sessions WHERE id = ?";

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

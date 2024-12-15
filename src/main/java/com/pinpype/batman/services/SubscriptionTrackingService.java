package com.pinpype.batman.services;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pinpype.batman.builders.QueryBuilder;
import com.pinpype.batman.builders.QueryStringBuilder;
import com.pinpype.batman.dto.CreateSubscriptionTrackingDto;
import com.pinpype.batman.dto.UpdateSubscriptionTrackingDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataQueryFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;

@Service
public class SubscriptionTrackingService {

    @Autowired
    private ObjectMapper objectMapper;

        public Long getCount(Connection connection, List<DataFilter> dataFilters) throws Exception {

        dataFilters.removeIf(
                v -> v.getDataTypeFilter() == DataTypeFilter.LIMIT || v.getDataTypeFilter() == DataTypeFilter.OFFSET);

        QueryBuilder queryBuilder = new QueryBuilder();

        queryBuilder
                .select(String.format(
                        "COUNT(*)"))
                .groupBy("st.id")
                .from("subscription_trackings st");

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

    public List<Map<String, Object>> getAll(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields) throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();

        String[] mainColumns = List
                .of(ModelField.subscriptionTrackingFields)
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

        String queryMainColumns = new QueryStringBuilder().setPrefix("st").setColumn(mainColumns)
                .getQueryColumns();

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = String.join(", ",
                List.of(queryMainColumns).stream()
                        .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

        queryBuilder
                                .select(String.format(
                        "JSON_OBJECT(%s)",
                        resultColumns))
                .from("subscription_trackings st");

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

    public Map<String, Object> createOne(Connection connection, CreateSubscriptionTrackingDto inputDto)
            throws Exception {
        Long activeId = null;

        String sql = String.format("{CALL create_subscription_tracking(%s)}", IntStream.range(0, 13)
        .mapToObj(i -> "?")
        .collect(Collectors.joining(",")));
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setObject(1, inputDto.getUserId());
            cs.setObject(2, inputDto.getSubscriptionPaymentId());
            cs.setObject(3, inputDto.getAmountPaid());
            cs.setObject(4, inputDto.getDescription());
            cs.setObject(5, inputDto.getStatus() != null ? inputDto.getStatus().toString() : null);
            cs.setObject(6, inputDto.getAutoRenew());
            cs.setObject(7, inputDto.getStartDate() != null
                    ? Timestamp.valueOf(DateHelper
                            .convertStringToLocalDateTime(inputDto.getStartDate(), DateHelper.DATE_TIME))
                    : null);
            cs.setObject(8, inputDto.getEndDate() != null
                    ? Timestamp.valueOf(DateHelper
                            .convertStringToLocalDateTime(inputDto.getEndDate(), DateHelper.DATE_TIME))
                    : null);
            cs.setObject(9, inputDto.getShopLimit());
            cs.setObject(10, inputDto.getCurrentShopCount());
            cs.setObject(11, inputDto.getUserLimit());
            cs.setObject(12, inputDto.getCurrentUserCount());
            cs.registerOutParameter(13, Types.BIGINT);

            Boolean hasRS = cs.execute();

            activeId = cs.getLong(13);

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

        dataFilters.add(new DataFilter("feid", "st.id",
                DataTypeFilter.FILTER,
                DataOperatorTypeFilter.EQUAL,
                DataFormatTypeFilter.STRING, Optional.of(activeId)));

        List<Map<String, Object>> data = this.getAll(connection, dataFilters, Optional.of(List.of()),
                Optional.of(List.of()));

        return data.size() > 0 ? data.get(0) : null;
    }

    public Map<String, Object> updateOne(Connection connection, Long inputId, UpdateSubscriptionTrackingDto inputDto)
            throws Exception {

        Long activeId = null;

        String sql = String.format("{CALL update_subscription_tracking(%s)}", IntStream.range(0, 19)
                .mapToObj(i -> "?")
                .collect(Collectors.joining(",")));
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setObject(1, inputId);
            cs.setObject(2, inputDto.getUserId());
            cs.setObject(3, inputDto.getSubscriptionPaymentId());
            cs.setObject(4, inputDto.getAmountPaid());
            cs.setObject(5, inputDto.getDescription());
            cs.setObject(6, inputDto.getStatus() != null ? inputDto.getStatus().toString() : null);
            cs.setObject(7, inputDto.getAutoRenew());
            cs.setObject(8, inputDto.getStartDate() != null
                    ? Timestamp.valueOf(DateHelper
                            .convertStringToLocalDateTime(inputDto.getStartDate(), DateHelper.DATE_TIME))
                    : null);
            cs.setObject(9, inputDto.getEndDate() != null
                    ? Timestamp.valueOf(DateHelper
                            .convertStringToLocalDateTime(inputDto.getEndDate(), DateHelper.DATE_TIME))
                    : null);
            cs.setObject(10, inputDto.getShopLimit());
            cs.setObject(11, inputDto.getShopLimitAction());
            cs.setObject(12, inputDto.getUserLimit());
            cs.setObject(13, inputDto.getUserLimitAction());
            cs.setObject(14, inputDto.getCurrentShopCount());
            cs.setObject(15, inputDto.getCurrentShopCountAction());
            cs.setObject(16, inputDto.getCurrentUserCount());
            cs.setObject(17, inputDto.getCurrentUserCountAction());
            cs.setObject(18, inputDto.getClearDescription());
            cs.registerOutParameter(19, Types.BIGINT);

            Boolean hasRS = cs.execute();

            activeId = cs.getLong(19);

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

        dataFilters.add(new DataFilter("feid", "st.id",
                DataTypeFilter.FILTER,
                DataOperatorTypeFilter.EQUAL,
                DataFormatTypeFilter.STRING, Optional.of(activeId)));

        List<Map<String, Object>> data = this.getAll(connection, dataFilters, Optional.of(List.of()),
                Optional.of(List.of()));

        return data.size() > 0 ? data.get(0) : null;
    }

    public void deleteMany(Connection connection, List<Long> inputIds) throws Exception {

        String sql = "UPDATE subscription_trackings SET is_deleted = ? WHERE id = ?";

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

        String sql = "DELETE FROM subscription_trackings WHERE id = ?";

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
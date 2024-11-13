package com.pinpype.batman.services;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.pinpype.batman.builders.QueryBuilder;
import com.pinpype.batman.builders.QueryStringBuilder;
import com.pinpype.batman.dto.CreateSubscriptionTrackingDto;
import com.pinpype.batman.dto.UpdateSubscriptionTrackingDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFilterQuery;
import com.pinpype.batman.models.SubscriptionTracking;
import com.pinpype.batman.models.SubscriptionTrackingStatus;

@Service
public class SubscriptionTrackingService {

    public void mapResultSetToModel(SubscriptionTracking model, ResultSet resultSet, String inputPrefix)
            throws SQLException {
        String prefix = inputPrefix != "" ? inputPrefix : "";
        Long id = resultSet.getLong(String.format("%sid", prefix));
        Long userId = resultSet.getLong(String.format("%suser_id", prefix));
        Long subscriptionPaymentId = resultSet.getLong(String.format("%ssubscription_payment_id", prefix));
        BigDecimal amountPaid = resultSet.getBigDecimal(String.format("%samount_paid", prefix));
        String status = resultSet.getString(String.format("%sstatus", prefix));
        String description = resultSet.getString(String.format("%sdescription", prefix));
        Boolean autoRenew = resultSet.getBoolean(String.format("%sauto_renew", prefix));
        Timestamp startDate = resultSet.getTimestamp(String.format("%sstart_date", prefix));
        Timestamp endDate = resultSet.getTimestamp(String.format("%send_date", prefix));
        Timestamp createdAt = resultSet.getTimestamp(String.format("%screated_at", prefix));
        Timestamp updatedAt = resultSet.getTimestamp(String.format("%supdated_at", prefix));

        model.setId(id);
        model.setUserId(userId);
        model.setSubscriptionPaymentId(subscriptionPaymentId);
        model.setAmountPaid(amountPaid);
        model.setStatus(SubscriptionTrackingStatus.valueOf(status));
        model.setDescription(description);
        model.setAutoRenew(autoRenew);
        model.setStartDate(DateHelper.convertTimestampToOffsetDateTime(startDate));
        model.setEndDate(DateHelper.convertTimestampToOffsetDateTime(endDate));
        model.setCreatedAt(DateHelper.convertTimestampToOffsetDateTime(createdAt));
        model.setUpdatedAt(DateHelper.convertTimestampToOffsetDateTime(updatedAt));
    }

    public Long getCount(Connection connection, List<DataFilter> dataFilters) throws Exception {
        QueryBuilder queryBuilder = new QueryBuilder();

        queryBuilder
                .select(String.format(
                        "COUNT(*)"))
                .groupBy("st.id")
                .from("subscription_trackings st");

        DataFilterQuery dataFilterQuery = new DataFilterQuery();

        dataFilterQuery.filter(dataFilters, queryBuilder);

        Long data = 0L;

        try (PreparedStatement ps = connection.prepareStatement(queryBuilder.build())) {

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
                        "%s",
                        resultColumns))
                .from("subscription_trackings st");

        DataFilterQuery dataFilterQuery = new DataFilterQuery();

        dataFilterQuery.filter(dataFilters, queryBuilder);

        try (PreparedStatement ps = connection.prepareStatement(queryBuilder.build())) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataFilterQuery.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                while (resultSet.next()) {
                    SubscriptionTracking item = new SubscriptionTracking();
                    mapResultSetToModel(item, resultSet, "st.");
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

    public SubscriptionTracking getById(Connection connection, Long inputId) throws Exception {
        SubscriptionTracking data = new SubscriptionTracking();
        String sql = "SELECT * FROM subscription_trackings WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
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

    public SubscriptionTracking createOne(Connection connection, CreateSubscriptionTrackingDto inputDto)
            throws Exception {
        Long activeId = null;

        String sql = "{CALL create_subscription_tracking(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setLong(1, inputDto.getUserId());
            cs.setLong(2, inputDto.getSubscriptionPaymentId());
            cs.setBigDecimal(3, inputDto.getAmountPaid());
            cs.setString(4, inputDto.getDescription());
            cs.setObject(5, inputDto.getStatus().toString());
            cs.setObject(6, inputDto.getAutoRenew());
            cs.setTimestamp(7, inputDto.getStartDate() != null
                    ? Timestamp.valueOf(inputDto.getStartDate().withOffsetSameInstant(ZoneOffset.UTC)
                            .toLocalDateTime())
                    : null);
            cs.setTimestamp(8, inputDto.getEndDate() != null
                    ? Timestamp.valueOf(inputDto.getEndDate().withOffsetSameInstant(ZoneOffset.UTC)
                            .toLocalDateTime())
                    : null);
            cs.setInt(9, inputDto.getShopLimit());
            cs.setInt(10, inputDto.getCurrentShopCount());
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

        return this.getById(connection, activeId);
    }

    public SubscriptionTracking updateOne(Connection connection, Long inputId, UpdateSubscriptionTrackingDto inputDto)
            throws Exception {

        Long activeId = null;

        String sql = "{CALL update_subscription_tracking(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setLong(1, inputId);
            cs.setLong(2, inputDto.getUserId());
            cs.setLong(3, inputDto.getSubscriptionPaymentId());
            cs.setBigDecimal(4, inputDto.getAmountPaid());
            cs.setString(5, inputDto.getDescription());
            cs.setObject(6, inputDto.getStatus().toString());
            cs.setObject(7, inputDto.getAutoRenew());
            cs.setTimestamp(8, inputDto.getStartDate() != null
                    ? Timestamp.valueOf(inputDto.getStartDate().withOffsetSameInstant(ZoneOffset.UTC)
                            .toLocalDateTime())
                    : null);
            cs.setTimestamp(9, inputDto.getEndDate() != null
                    ? Timestamp.valueOf(inputDto.getEndDate().withOffsetSameInstant(ZoneOffset.UTC)
                            .toLocalDateTime())
                    : null);
            cs.setInt(10, inputDto.getShopLimit());
            cs.setObject(11, inputDto.getShopLimitAction());
            cs.setInt(12, inputDto.getCurrentShopCount());
            cs.setObject(13, inputDto.getCurrentShopCountAction());
            cs.setObject(14, inputDto.getClearDescription());
            cs.registerOutParameter(15, Types.BIGINT);

            Boolean hasRS = cs.execute();

            activeId = cs.getLong(15);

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

        return this.getById(connection, activeId);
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
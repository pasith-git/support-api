package com.pinpype.batman.services;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.pinpype.batman.builders.QueryBuilder;
import com.pinpype.batman.builders.QueryStringBuilder;
import com.pinpype.batman.dto.CreateSubscriptionPlanDto;
import com.pinpype.batman.dto.UpdateSubscriptionPlanDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFilterQuery;
import com.pinpype.batman.models.SubscriptionPlan;

@Service
public class SubscriptionPlanService {

    public void mapResultSetToModel(SubscriptionPlan model, ResultSet resultSet, String inputPrefix)
            throws SQLException {
        String prefix = inputPrefix != "" ? inputPrefix : "";
        Long id = resultSet.getLong(String.format("%sid", prefix));
        String name = resultSet.getString(String.format("%sname", prefix));
        String description = resultSet.getString(String.format("%sdescription", prefix));
        Integer durationInDays = resultSet.getInt(String.format("%sduration_in_days", prefix));
        BigDecimal price = resultSet.getBigDecimal(String.format("%sprice", prefix));
        Timestamp createdAt = resultSet.getTimestamp(String.format("%screated_at", prefix));
        Timestamp updatedAt = resultSet.getTimestamp(String.format("%supdated_at", prefix));
        model.setId(id);
        model.setName(name);
        model.setDescription(description);
        model.setDurationInDays(durationInDays);
        model.setPrice(price);
        model.setCreatedAt(DateHelper.convertTimestampToOffsetDateTime(createdAt));
        model.setUpdatedAt(DateHelper.convertTimestampToOffsetDateTime(updatedAt));
    }

    public Long getCount(Connection connection, List<DataFilter> dataFilters) throws Exception {
        QueryBuilder queryBuilder = new QueryBuilder();

        queryBuilder
                .select(String.format(
                        "COUNT(*)"))
                .groupBy("sp.id")
                .from("subscription_plans sp");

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
                .of(ModelField.subscriptionPlanFields)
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

        String queryMainColumns = new QueryStringBuilder().setPrefix("sp").setColumn(mainColumns)
                .getQueryColumns();

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = String.join(", ",
                List.of(queryMainColumns).stream()
                        .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

        queryBuilder
                .select(String.format(
                        "%s",
                        resultColumns))
                .from("subscription_plans sp");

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
                    SubscriptionPlan item = new SubscriptionPlan();
                    mapResultSetToModel(item, resultSet, "sp.");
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

    public SubscriptionPlan getById(Connection connection, Long inputId) throws Exception {
        SubscriptionPlan data = new SubscriptionPlan();
        String sql = "SELECT * FROM subscription_plans WHERE id = ?";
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

    public SubscriptionPlan createOne(Connection connection, CreateSubscriptionPlanDto inputDto) throws Exception {
        Long activeId = null;

        String sql = "{CALL create_subscription_plan(?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setString(1, inputDto.getName());
            cs.setBigDecimal(2, inputDto.getPrice());
            cs.setString(3, inputDto.getDescription());
            cs.setInt(4, inputDto.getDurationInDays());
            cs.setInt(5, inputDto.getShopLimit());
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

        return this.getById(connection, activeId);
    }

    public SubscriptionPlan updateOne(Connection connection, Long inputId, UpdateSubscriptionPlanDto inputDto)
            throws Exception {

        Long activeId = null;

        String sql = "{CALL update_subscription_plan(?, ?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setLong(1, inputId);
            cs.setString(2, inputDto.getName());
            cs.setBigDecimal(3, inputDto.getPrice());
            cs.setString(4, inputDto.getDescription());
            cs.setInt(5, inputDto.getDurationInDays());
            cs.setObject(6, inputDto.getClearDescription());
            cs.setObject(7, inputDto.getShopLimit());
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

        return this.getById(connection, activeId);
    }

    public void deleteManyForever(Connection connection, List<Long> inputIds) throws Exception {

        String sql = "DELETE FROM subscription_plans WHERE id = ?";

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

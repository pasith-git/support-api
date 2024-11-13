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

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.pinpype.batman.builders.QueryBuilder;
import com.pinpype.batman.builders.QueryStringBuilder;
import com.pinpype.batman.dto.CreateWalletTransactionDto;
import com.pinpype.batman.dto.UpdateWalletTransactionDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFilterQuery;
import com.pinpype.batman.models.WalletProcessType;
import com.pinpype.batman.models.WalletTransaction;

@Service
public class WalletTransactionService {

    private static final Logger logger = LogManager.getLogger(WalletTransactionService.class);

    public void mapResultSetToModel(WalletTransaction model, ResultSet resultSet, String inputPrefix)
            throws SQLException {
        String prefix = inputPrefix != "" ? inputPrefix : "";
        Long id = resultSet.getLong(String.format("%sid", prefix));
        Long walletId = resultSet.getLong(String.format("%swallet_id", prefix));
        BigDecimal amount = resultSet.getBigDecimal(String.format("%samount", prefix));
        String transactionType = resultSet.getString(String.format("%stransaction_type", prefix));
        String description = resultSet.getString(String.format("%sdescription", prefix));
        Timestamp createdAt = resultSet.getTimestamp(String.format("%screated_at", prefix));
        Timestamp updatedAt = resultSet.getTimestamp(String.format("%supdated_at", prefix));
        model.setId(id);
        model.setWalletId(walletId);
        model.setAmount(amount);
        model.setDescription(description);
        model.setTransactionType(WalletProcessType.valueOf(transactionType));
        model.setCreatedAt(DateHelper.convertTimestampToOffsetDateTime(createdAt));
        model.setUpdatedAt(DateHelper.convertTimestampToOffsetDateTime(updatedAt));
    }

    public Long getCount(Connection connection, List<DataFilter> dataFilters) throws Exception {
        QueryBuilder queryBuilder = new QueryBuilder();

        queryBuilder
                .select(String.format(
                        "COUNT(*)"))
                .groupBy("wt.id")
                .from("wallet_transactions wt");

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

    public List<Map<String, Object>> getAll(Connection connection, List<DataFilter> dataFilters, Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields) throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();
        String[] mainColumns = List
                .of(ModelField.walletTransactionFields)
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

        String queryMainColumns = new QueryStringBuilder().setPrefix("wt").setColumn(mainColumns)
                .getQueryColumns();

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = String.join(", ",
                List.of(queryMainColumns).stream()
                        .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

        queryBuilder
                .select(String.format(
                        "%s",
                        resultColumns))
                .from("wallet_transactions wt");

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
                    WalletTransaction item = new WalletTransaction();
                    mapResultSetToModel(item, resultSet, "wt.");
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

    public WalletTransaction getById(Connection connection, Long inputId) throws Exception {
        WalletTransaction data = new WalletTransaction();
        String sql = "SELECT * FROM wallet_transactions WHERE id = ?";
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

    public WalletTransaction createOne(Connection connection, CreateWalletTransactionDto inputDto) throws Exception {
        Long activeId = null;

        String sql = "{CALL create_wallet_transaction(?, ?, ?, ?, ?)}";
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setLong(1, inputDto.getWalletId());
            cs.setObject(2, inputDto.getTransactionType().toString());
            cs.setBigDecimal(3, inputDto.getAmount());
            cs.setString(4, inputDto.getDescription());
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

        WalletTransaction data = this.getById(connection, activeId);

        logger.info(data.toString());

        return data;
    }

    public WalletTransaction updateOne(Connection connection, Long inputId, UpdateWalletTransactionDto inputDto) throws Exception {

        Long activeId = null;

        String sql = "{CALL update_wallet_transaction(?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setLong(1, inputId);
            cs.setLong(2, inputDto.getWalletId());
            cs.setObject(3, inputDto.getTransactionType().toString());
            cs.setBigDecimal(4, inputDto.getAmount());
            cs.setString(5, inputDto.getDescription());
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

        return this.getById(connection, activeId);
    }

    public void deleteManyForever(Connection connection, List<Long> inputIds) throws Exception {

        String sql = "DELETE FROM wallet_transactions WHERE id = ?";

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

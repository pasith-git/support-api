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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.pinpype.batman.builders.QueryBuilder;
import com.pinpype.batman.builders.QueryStringBuilder;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.dto.CreateWalletDto;
import com.pinpype.batman.dto.UpdateWalletDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFilterQuery;
import com.pinpype.batman.models.Wallet;
import com.zaxxer.hikari.HikariDataSource;

@Service
public class WalletService {

    @Autowired
    private HikariConnector hikariConnector;

    public void mapResultSetToModel(Wallet model, ResultSet resultSet, String inputPrefix) throws SQLException {
        String prefix = inputPrefix != "" ? inputPrefix : "";
        Long id = resultSet.getLong(String.format("%sid", prefix));
        String name = resultSet.getString(String.format("%sname", prefix));
        String refNumber = resultSet.getString(String.format("%sref_number", prefix));
        BigDecimal amount = resultSet.getBigDecimal(String.format("%samount", prefix));
        Boolean isActive = resultSet.getBoolean(String.format("%sis_active", prefix));
        Boolean isDeleted = resultSet.getBoolean(String.format("%sis_deleted", prefix));
        Timestamp createdAt = resultSet.getTimestamp(String.format("%screated_at", prefix));
        Timestamp updatedAt = resultSet.getTimestamp(String.format("%supdated_at", prefix));
        model.setId(id);
        model.setName(name);
        model.setRefNumber(refNumber);
        model.setAmount(amount);
        model.setIsActive(isActive);
        model.setIsDeleted(isDeleted);
        model.setCreatedAt(DateHelper.convertToOffsetDateTime(createdAt));
        model.setUpdatedAt(DateHelper.convertToOffsetDateTime(updatedAt));
    }

    public Long getCount(Connection connection, List<DataFilter> dataFilters) throws Exception {
        HikariDataSource dataSource = hikariConnector.connect();
        QueryBuilder queryBuilder = new QueryBuilder();

        queryBuilder
                .select(String.format(
                        "COUNT(*)"))
                .groupBy("w.id")
                .from("wallets w");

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
                .of(ModelField.walletFields)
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

        String queryMainColumns = new QueryStringBuilder().setPrefix("w").setColumn(mainColumns)
                .getQueryColumns();

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = String.join(", ",
                List.of(queryMainColumns).stream()
                        .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

        queryBuilder
                .select(String.format(
                        "%s",
                        resultColumns))
                .from("wallets w");

        DataFilterQuery dataFilterQuery = new DataFilterQuery();

        dataFilterQuery.filter(dataFilters, queryBuilder);

        try (
                PreparedStatement ps = connection.prepareStatement(queryBuilder.build())) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataFilterQuery.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                while (resultSet.next()) {
                    Wallet item = new Wallet();
                    mapResultSetToModel(item, resultSet, "w.");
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

    public Wallet getById(Connection connection, Long inputId) throws Exception {
        Wallet data = new Wallet();
        String sql = "SELECT * FROM wallets WHERE id = ?";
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

    public Wallet getByIdAndUserId(Long inputId, Long userId) throws Exception {
        Wallet data = new Wallet();
        HikariDataSource dataSource = hikariConnector.connect();
        String sql = "SELECT * FROM wallets WHERE id = ? AND user_id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, inputId);
            ps.setLong(2, userId);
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

    public Wallet createOne(Connection connection, CreateWalletDto inputDto) throws Exception {
        Long activeId = null;

        HikariDataSource dataSource = hikariConnector.connect();

        String sql = "{CALL create_wallet(?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setString(1, inputDto.getName());
            cs.setString(2, inputDto.getRefNumber());
            cs.setBigDecimal(3, inputDto.getAmount());
            cs.setLong(4, inputDto.getUserId());
            cs.setBoolean(5, inputDto.getIsActive());
            cs.setBoolean(6, inputDto.getIsDeleted());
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

    public Wallet updateOne(Connection connection, Long inputId, UpdateWalletDto inputDto) throws Exception {

        Long activeId = null;


        String sql = "{CALL update_wallet(?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setLong(1, inputId);
            cs.setObject(2, inputDto.getName());
            cs.setObject(3, inputDto.getRefNumber());
            cs.setObject(4, inputDto.getAmount());
            cs.setObject(5, inputDto.getUserId());
            cs.setObject(6, inputDto.getIsActive());
            cs.setObject(7, inputDto.getIsDeleted());
            cs.setObject(8, inputDto.getAction());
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

        return this.getById(connection, activeId);
    }

    public void deleteMany(Connection connection, List<Long> inputIds, Boolean isDeleted) throws Exception {

        String sql = "UPDATE wallets SET is_deleted = ? WHERE id = ?";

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

    public void deleteManyForever(Connection connection,List<Long> inputIds) throws Exception {


        String sql = "DELETE FROM wallets WHERE id = ?";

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

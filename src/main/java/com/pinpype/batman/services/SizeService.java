package com.pinpype.batman.services;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pinpype.batman.builders.QueryBuilder;
import com.pinpype.batman.builders.QueryStringBuilder;
import com.pinpype.batman.dto.CreateSizeDto;
import com.pinpype.batman.dto.UpdateSizeDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataQueryFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.models.Size;
import com.pinpype.batman.models.projectors.ShopProjector;

@Service
public class SizeService {

    @Autowired
    private ObjectMapper objectMapper;

    public List<Map<String, Object>> getAll(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields) throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();

        String[] mainColumns = List
                .of(ModelField.sizeFields)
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

        String queryMainColumns = new QueryStringBuilder().setPrefix("s").setColumn(mainColumns)
                .getQueryColumns();

        String[] shopColums = { "id", "name" };

        Boolean roleFieldExists = excludeFields.isPresent()
                ? !excludeFields.get().contains("shops")
                : includeFields.isPresent() ? includeFields.get().contains("shops") : true;

        String queryShopColumns = roleFieldExists ? "'shops', "
                + new QueryStringBuilder().setPrefix("sh").setColumn(shopColums)
                        .getQueryJoinColumnSafetyAsJsonArray()
                : "";

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = String.join(", ",
                List.of(queryMainColumns, queryShopColumns).stream()
                        .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

        queryBuilder
                .select(String.format(
                        "JSON_OBJECT(%s)",
                        resultColumns))
                .join("LEFT JOIN shop_sizes ss ON ss.size_id = s.id")
                .join("LEFT JOIN shops sh ON sh.id = ss.shop_id")
                .groupBy("s.id")
                .from("sizes s");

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

    public Size getOneByIdAndShopIds(Connection connection, Long id, Set<ShopProjector> shops) throws Exception {
        List<DataFilter> sizeDataFilters = new ArrayList<DataFilter>();

        sizeDataFilters.add(new DataFilter("s1", "s.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.LIKE,
                DataFormatTypeFilter.STRING,
                Optional.of(id)));

        sizeDataFilters.add(new DataFilter("s2", "sh.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.ANY,
                DataFormatTypeFilter.STRING,
                Optional.of(String.format(" sh.id IN (%s) ",
                        shops.stream()
                                .map(shop -> String
                                        .valueOf(shop.getId()))
                                .collect(Collectors.joining(
                                        ", "))))));

        List<Map<String, Object>> activeSizes = this.getAll(
                connection, sizeDataFilters,
                Optional.of(List.of()),
                Optional.of(List.of()));

        if (activeSizes.size() == 0) {
            throw new HttpException("Size not found`", HttpStatus.NOT_FOUND);
        }

        Size activeSize = objectMapper.convertValue(activeSizes.get(0),
                new TypeReference<Size>() {

                });

        return activeSize;
    }

    public Set<Size> getManyByIdsAndShopIds(Connection connection, Set<Long> ids, Set<Long> shopIds) throws Exception {
        List<DataFilter> sizeDataFilters = new ArrayList<DataFilter>();

        sizeDataFilters.add(new DataFilter("s1", "s.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.ANY,
                DataFormatTypeFilter.STRING,
                Optional.of(String.format(" s.id IN (%s) ",
                        ids.stream()
                                .map(id -> String
                                        .valueOf(id))
                                .collect(Collectors.joining(
                                        ", "))))));

        sizeDataFilters.add(new DataFilter("s2", "sh.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.ANY,
                DataFormatTypeFilter.STRING,
                Optional.of(String.format(" sh.id IN (%s) ",
                        shopIds.stream()
                                .map(id -> String
                                        .valueOf(id))
                                .collect(Collectors.joining(
                                        ", "))))));

        List<Map<String, Object>> activeSizes = this.getAll(
                connection, sizeDataFilters,
                Optional.of(List.of()),
                Optional.of(List.of()));

        Set<Size> result = objectMapper.convertValue(activeSizes,
                new TypeReference<Set<Size>>() {

                });

        return result;
    }

    public Long getCount(Connection connection, List<DataFilter> dataFilters) throws Exception {

        dataFilters.removeIf(
                v -> v.getDataTypeFilter() == DataTypeFilter.LIMIT || v.getDataTypeFilter() == DataTypeFilter.OFFSET);

        QueryBuilder queryBuilder = new QueryBuilder();

        queryBuilder
                .select(String.format(
                        "COUNT(DISTINCT s.id)"))
                .join("LEFT JOIN shop_sizes ss ON ss.size_id = s.id")
                .join("LEFT JOIN shops sh ON sh.id = ss.shop_id")
                .from("sizes s");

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

    public Map<String, Object> createOne(Connection connection, CreateSizeDto inputDto) throws Exception {
        Long activeId = null;

        String sql = String.format("{CALL create_size(%s)}", IntStream.range(0, 5)
                .mapToObj(i -> "?").collect(Collectors.joining(",")));
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setObject(1, inputDto.getName());
            cs.setObject(2, inputDto.getDescription());
            cs.setObject(3, inputDto.getIsDeleted());
            cs.setObject(4,
                    inputDto.getShopIds().size() > 0
                            ? String.join(", ", inputDto.getShopIds().stream().map(v -> v.toString()).toList())
                            : null);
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

        List<DataFilter> dataFilters = new ArrayList<DataFilter>();

        dataFilters.add(new DataFilter("feid", "s.id",
                DataTypeFilter.FILTER,
                DataOperatorTypeFilter.EQUAL,
                DataFormatTypeFilter.STRING, Optional.of(activeId)));

        List<Map<String, Object>> data = this.getAll(connection, dataFilters, Optional.of(List.of()),
                Optional.of(List.of()));

        return data.size() > 0 ? data.get(0) : null;
    }

    public Map<String, Object> updateOne(Connection connection, Long inputId, UpdateSizeDto inputDto) throws Exception {

        Long activeId = null;

        String sql = String.format("{CALL update_size(%s)}", IntStream.range(0, 7)
                .mapToObj(i -> "?").collect(Collectors.joining(",")));
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setObject(1, inputId);
            cs.setObject(2, inputDto.getName());
            cs.setObject(3, inputDto.getDescription());
            cs.setObject(4, inputDto.getIsDeleted());
            cs.setObject(5, inputDto.getClearShops());
            cs.setObject(6, inputDto.getClearDescription());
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

        String sql = "UPDATE sizes SET is_deleted = ? WHERE id = ?";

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

    public void deleteManyForever(Connection connection, Set<Long> inputIds) throws Exception {

        String sql = "DELETE FROM sizes WHERE id = ?";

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

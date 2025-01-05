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
import com.pinpype.batman.dto.CreateShopDto;
import com.pinpype.batman.dto.UpdateShopDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataQueryFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.models.Shop;

@Service
public class ShopService {

    @Autowired
    private ObjectMapper objectMapper;

    public List<Map<String, Object>> getAll(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields) throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();

        String[] mainColumns = List
                .of(ModelField.shopFields)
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

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = String.join(", ",
                List.of(queryMainColumns).stream()
                        .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

        queryBuilder
                                .select(String.format(
                        "JSON_OBJECT(%s)",
                        resultColumns))
                .from("shops s");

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

    public Shop getOneById(Connection connection, Long id) throws Exception {
        List<DataFilter> shopDataFilters = new ArrayList<DataFilter>();

        shopDataFilters.add(new DataFilter("sh", "sh.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.LIKE,
                DataFormatTypeFilter.STRING,
                Optional.of(id)));
    
        List<Map<String, Object>> activeShops = this.getAll(
                connection, shopDataFilters,
                Optional.of(List.of()),
                Optional.of(List.of()));

        if (activeShops.size() == 0) {
            throw new HttpException("Shop not found`", HttpStatus.NOT_FOUND);
        }

        Shop result = objectMapper.convertValue(activeShops.get(0),
                new TypeReference<Shop>() {

                });

        return result;

            }

        public Set<Shop> getManyByIds(Connection connection, Set<Long> ids) throws Exception {
        List<DataFilter> shopDataFilters = new ArrayList<DataFilter>();
        shopDataFilters.add(new DataFilter("sh", "sh.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.ANY,
                DataFormatTypeFilter.STRING,
                Optional.of(String.format(" sh.id IN (%s) ",
                ids.stream().map(v -> v.toString()).collect(Collectors.joining(", "))))));

        List<Map<String, Object>> activeShops = this.getAll(connection, shopDataFilters,
                Optional.of(List.of()),
                Optional.of(List.of()));

                Set<Shop> result = objectMapper.convertValue(activeShops,
                new TypeReference<Set<Shop>>() {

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
                .from("shops s");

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

    public Map<String, Object> createOne(Connection connection, CreateShopDto inputDto) throws Exception {
        Long activeId = null;

        String sql = String.format("{CALL create_shop(%s)}", IntStream.range(0, 10)
        .mapToObj(i -> "?")
        .collect(Collectors.joining(",")));
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setObject(1, inputDto.getSubscriptionTrackingId());
            cs.setObject(2, inputDto.getName());
            cs.setObject(3, inputDto.getDescription());
            cs.setObject(4, inputDto.getAddress());
            cs.setObject(5, inputDto.getPhone());
            cs.setObject(6, inputDto.getEmail());
            cs.setObject(7, inputDto.getWebsite());
            cs.setObject(8, inputDto.getLogoImagePath());
            cs.setObject(9, inputDto.getIsActive());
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
                Optional.of(List.of("password")));

        return data.size() > 0 ? data.get(0) : null;
    }

    public Map<String, Object> updateOne(Connection connection, Long inputId, UpdateShopDto inputDto) throws Exception {

        Long activeId = null;

        String sql = String.format("{CALL update_shop(%s)}", IntStream.range(0, 17)
        .mapToObj(i -> "?")
        .collect(Collectors.joining(",")));
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setObject(1, inputId);
            cs.setObject(2, inputDto.getSubscriptionTrackingId());
            cs.setObject(3, inputDto.getName());
            cs.setObject(4, inputDto.getDescription());
            cs.setObject(5, inputDto.getAddress());
            cs.setObject(6, inputDto.getPhone());
            cs.setObject(7, inputDto.getEmail());
            cs.setObject(8, inputDto.getWebsite());
            cs.setObject(9, inputDto.getLogoImagePath());
            cs.setObject(10, inputDto.getIsActive());
            cs.setObject(11, inputDto.getClearDescription());
            cs.setObject(12, inputDto.getClearAddress());
            cs.setObject(13, inputDto.getClearPhone());
            cs.setObject(14, inputDto.getClearEmail());
            cs.setObject(15, inputDto.getClearWebsite());
            cs.setObject(16, inputDto.getClearLogoImagePath());
            cs.registerOutParameter(17, Types.BIGINT);

            Boolean hasRS = cs.execute();

            activeId = cs.getLong(17);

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

    public void clearManyLogoImage(Connection connection, Set<Long> inputIds) throws Exception {

        String sql = "UPDATE shops SET logo_image_path = ? WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            for (Long inputId : inputIds) {
                ps.setNull(1, Types.VARCHAR);
                ps.setLong(2, inputId);
                ps.addBatch();

            }

            ps.executeBatch();

        } catch (Exception e) {
            throw e;
        }

        
    }

    public void deleteMany(Connection connection, Set<Long> inputIds) throws Exception {

        String sql = "UPDATE shops SET is_active = ? WHERE id = ?";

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

        String sql = "DELETE FROM shops WHERE id = ?";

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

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
import com.pinpype.batman.dto.CreateProductStockDto;
import com.pinpype.batman.dto.UpdateProductStockDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataQueryFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.models.ProductStock;

@Service
public class ProductStockService {

    @Autowired
    private ObjectMapper objectMapper;

    public List<Map<String, Object>> getAll(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields) throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();

        String[] mainColumns = List
                .of(ModelField.productStockFields)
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

        String[] shopColums = { "id", "name" };

        Boolean shopFieldExists = excludeFields.isPresent()
                ? !excludeFields.get().contains("shop")
                : includeFields.isPresent() ? includeFields.get().contains("shop") : true;

        String queryShopColumns = shopFieldExists ? "'shop', "
                + new QueryStringBuilder().setPrefix("sh").setColumn(shopColums)
                        .getQueryJoinColumnSafetyAsJson()
                : "";

        String[] sizeColums = { "id", "name" };

        Boolean sizeFieldExists = excludeFields.isPresent()
                ? !excludeFields.get().contains("size")
                : includeFields.isPresent() ? includeFields.get().contains("size") : true;

        String querySizeColumns = sizeFieldExists
                ? "'size', " + new QueryStringBuilder().setPrefix("sz").setColumn(sizeColums)
                        .getQueryJoinColumnSafetyAsJson()
                : "";

        String[] currencyColumns = { "id", "name", "symbol", "code" };

        Boolean currencyFieldExists = excludeFields.isPresent()
                ? !excludeFields.get().contains("currency")
                : includeFields.isPresent() ? includeFields.get().contains("currency") : true;

        String queryCurrencyColumns = currencyFieldExists ? "'currency', "
                + new QueryStringBuilder().setPrefix("c").setColumn(currencyColumns)
                        .getQueryJoinColumnSafetyAsJson()
                : "";

        String[] productColumns = { "id", "name", "original_main_image_file_name", "main_image_path"  };

        Boolean productFieldExists = excludeFields.isPresent()
                ? !excludeFields.get().contains("product")
                : includeFields.isPresent() ? includeFields.get().contains("product") : true;

        String queryProductColumns = productFieldExists ? "'product', " + new QueryStringBuilder().setPrefix("p")
                .setColumn(productColumns).getQueryJoinColumnSafetyAsJson() : "";

        String queryMainColumns = new QueryStringBuilder().setPrefix("ps").setColumn(mainColumns)
                .getQueryColumns();

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = String.join(", ",
                List.of(queryMainColumns, querySizeColumns, queryShopColumns, queryCurrencyColumns, queryProductColumns)
                        .stream()
                        .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

        queryBuilder
                .select(String.format(
                        "JSON_OBJECT(%s)",
                        resultColumns))
                .join("LEFT JOIN products p ON p.id = ps.product_id")
                .join("LEFT JOIN shop_products sp ON sp.product_id = p.id")
                .join("LEFT JOIN shops sh ON sh.id = sp.shop_id")
                .join("LEFT JOIN sizes sz ON sz.id = ps.size_id")
                .join("LEFT JOIN currencies c ON c.id = ps.currency_id")
                .groupBy("ps.id")
                .from("product_stocks ps");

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

    public ProductStock getOneById(Connection connection, Long id) throws Exception {
        List<DataFilter> productStockDataFilters = new ArrayList<DataFilter>();

        productStockDataFilters.add(new DataFilter("p1", "ps.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.LIKE,
                DataFormatTypeFilter.STRING,
                Optional.of(id)));

        List<Map<String, Object>> activeProductStocks = this.getAll(
                connection, productStockDataFilters,
                Optional.of(List.of()),
                Optional.of(List.of()));

        if (activeProductStocks.size() == 0) {
            throw new HttpException("Product stock not found`", HttpStatus.NOT_FOUND);
        }

        ProductStock result = objectMapper.convertValue(activeProductStocks.get(0),
                new TypeReference<ProductStock>() {

                });

        return result;
    }

    public Set<ProductStock> getManyByIdsAndShopIds(Connection connection, Set<Long> ids, Set<Long> shopIds) throws Exception {
        List<DataFilter> productStockDataFilters = new ArrayList<DataFilter>();

        productStockDataFilters.add(new DataFilter("p1", "ps.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.ANY,
                DataFormatTypeFilter.STRING,
                Optional.of(String.format(" ps.id IN (%s) ",
                        ids.stream()
                                .map(id -> String
                                        .valueOf(id))
                                .collect(Collectors.joining(
                                        ", "))))));

        productStockDataFilters.add(new DataFilter("p2", "sh.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.ANY,
                DataFormatTypeFilter.STRING,
                Optional.of(String.format(" sh.id IN (%s) ",
                        shopIds.stream()
                                .map(id -> String
                                        .valueOf(id))
                                .collect(Collectors.joining(
                                        ", "))))));

        List<Map<String, Object>> activeProductStocks = this.getAll(connection, productStockDataFilters,
                Optional.of(List.of()),
                Optional.of(List.of()));

        Set<ProductStock> result = objectMapper.convertValue(activeProductStocks,
                new TypeReference<Set<ProductStock>>() {

                });
        return result;
    }

    public Long getCount(Connection connection, List<DataFilter> dataFilters) throws Exception {

        dataFilters.removeIf(
                v -> v.getDataTypeFilter() == DataTypeFilter.LIMIT || v.getDataTypeFilter() == DataTypeFilter.OFFSET);

        QueryBuilder queryBuilder = new QueryBuilder();

        queryBuilder
                .select(String.format(
                        "COUNT(DISTINCT ps.id)"))
                .join("LEFT JOIN products p ON p.id = ps.product_id")
                .join("LEFT JOIN shop_products sp ON sp.product_id = p.id")
                .join("LEFT JOIN shops sh ON sh.id = sp.shop_id")
                .from("product_stocks ps");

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

    public Map<String, Object> createOne(Connection connection, CreateProductStockDto inputDto) throws Exception {
        Long activeId = null;

        String sql = String.format("{CALL create_product_stock(%s)}", IntStream.range(0, 9)
                .mapToObj(i -> "?").collect(Collectors.joining(",")));
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setObject(1, inputDto.getPrice());
            cs.setObject(2, inputDto.getQuantity());
            cs.setObject(3, inputDto.getProductId());
            cs.setObject(4, inputDto.getSizeId());
            cs.setObject(5, inputDto.getCurrencyId());
            cs.setObject(6, inputDto.getDescription());
            cs.setObject(7, inputDto.getIsDeleted());
            cs.setObject(8, inputDto.getShopId());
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

        dataFilters.add(new DataFilter("feid", "ps.id",
                DataTypeFilter.FILTER,
                DataOperatorTypeFilter.EQUAL,
                DataFormatTypeFilter.STRING, Optional.of(activeId)));

        List<Map<String, Object>> data = this.getAll(connection, dataFilters, Optional.of(List.of()),
                Optional.of(List.of()));

        return data.size() > 0 ? data.get(0) : null;
    }

    public Map<String, Object> updateOne(Connection connection, Long inputId, UpdateProductStockDto inputDto)
            throws Exception {

        Long activeId = null;

        String sql = String.format("{CALL update_product_stock(%s)}", IntStream.range(0, 12)
                .mapToObj(i -> "?").collect(Collectors.joining(",")));
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setObject(1, inputId);
            cs.setObject(2, inputDto.getPrice());
            cs.setObject(3, inputDto.getQuantity());
            cs.setObject(4, inputDto.getProductId());
            cs.setObject(5, inputDto.getSizeId());
            cs.setObject(6, inputDto.getCurrencyId());
            cs.setObject(7, inputDto.getDescription());
            cs.setObject(8, inputDto.getIsDeleted());
            cs.setObject(9, inputDto.getClearDescription());
            cs.setObject(10, inputDto.getAction());
            cs.setObject(11, inputDto.getShopId());
            cs.registerOutParameter(12, Types.BIGINT);

            Boolean hasRS = cs.execute();

            activeId = cs.getLong(12);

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

        dataFilters.add(new DataFilter("feid", "ps.id",
                DataTypeFilter.FILTER,
                DataOperatorTypeFilter.EQUAL,
                DataFormatTypeFilter.STRING, Optional.of(activeId)));

        List<Map<String, Object>> data = this.getAll(connection, dataFilters, Optional.of(List.of()),
                Optional.of(List.of()));

        return data.size() > 0 ? data.get(0) : null;
    }

    public void deleteMany(Connection connection, List<Long> inputIds) throws Exception {

        String sql = "UPDATE product_stocks SET is_deleted = ? WHERE id = ?";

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

        String sql = "DELETE FROM product_stocks WHERE id = ?";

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

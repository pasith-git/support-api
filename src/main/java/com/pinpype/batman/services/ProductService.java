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
import com.pinpype.batman.dto.CreateProductDto;
import com.pinpype.batman.dto.UpdateProductDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataQueryFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.models.Product;
import com.pinpype.batman.models.Shop;
import com.pinpype.batman.models.projectors.ShopProjector;

@Service
public class ProductService {

    @Autowired
    private ObjectMapper objectMapper;

    public List<Map<String, Object>> getAll(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields) throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();

        String[] mainColumns = List
                .of(ModelField.productFields)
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

        String queryMainColumns = new QueryStringBuilder().setPrefix("p").setColumn(mainColumns)
                .getQueryColumns();

        String[] shopColums = { "id", "name" };

        Boolean roleFieldExists = excludeFields.isPresent()
                ? !excludeFields.get().contains("shops")
                : includeFields.isPresent() ? includeFields.get().contains("shops") : true;

        String queryShopColumns = roleFieldExists ? "'shops', "
                + new QueryStringBuilder().setPrefix("sh").setColumn(shopColums)
                        .getQueryJoinColumnSafetyAsJsonArray()
                : "";

        String[] brandColums = { "id", "name" };

        Boolean brandFieldExists = excludeFields.isPresent()
                ? !excludeFields.get().contains("brand")
                : includeFields.isPresent() ? includeFields.get().contains("brand") : true;

        String queryBrandColumns = brandFieldExists ? "'brand', "
                + new QueryStringBuilder().setPrefix("b").setColumn(brandColums)
                        .getQueryJoinColumnSafetyAsJson()
                : "";

        String[] categoryColums = { "id", "name" };

        Boolean categoryFieldExists = excludeFields.isPresent()
                ? !excludeFields.get().contains("category")
                : includeFields.isPresent() ? includeFields.get().contains("category") : true;

        String queryCategoryColumns = categoryFieldExists ? "'category', "
                + new QueryStringBuilder().setPrefix("c").setColumn(categoryColums)
                        .getQueryJoinColumnSafetyAsJson()
                : "";

        String[] typeColums = { "id", "name" };

        Boolean typeFieldExists = excludeFields.isPresent()
                ? !excludeFields.get().contains("type")
                : includeFields.isPresent() ? includeFields.get().contains("type") : true;

        String queryTypeColumns = typeFieldExists ? "'type', "
                + new QueryStringBuilder().setPrefix("t").setColumn(typeColums)
                        .getQueryJoinColumnSafetyAsJson()
                : "";

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = String.join(", ",
                List.of(queryMainColumns, queryShopColumns, queryCategoryColumns, queryTypeColumns, queryBrandColumns)
                        .stream()
                        .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

        queryBuilder
                .select(String.format(
                        "JSON_OBJECT(%s)",
                        resultColumns))
                .join("LEFT JOIN shop_products sp ON sp.product_id = p.id")
                .join("LEFT JOIN shops sh ON sh.id = sp.shop_id")
                .join("LEFT JOIN brands b ON b.id = p.brand_id")
                .join("LEFT JOIN categories c ON c.id = p.category_id")
                .join("LEFT JOIN types t ON t.id = p.type_id")
                .groupBy("p.id")
                .from("products p");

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

    public Product getOneByIdAndShopIds(Connection connection, Long id, Set<ShopProjector> shops) throws Exception {
        List<DataFilter> productDataFilters = new ArrayList<DataFilter>();

        productDataFilters.add(new DataFilter("p1", "p.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.LIKE,
                DataFormatTypeFilter.STRING,
                Optional.of(id)));

        productDataFilters.add(new DataFilter("p2", "sh.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.ANY,
                DataFormatTypeFilter.STRING,
                Optional.of(String.format(" sh.id IN (%s) ",
                        shops.stream()
                                .map(shop -> String
                                        .valueOf(shop.getId()))
                                .collect(Collectors.joining(
                                        ", "))))));

        List<Map<String, Object>> activeProducts = this.getAll(
                connection, productDataFilters,
                Optional.of(List.of()),
                Optional.of(List.of()));

        if (activeProducts.size() == 0) {
            throw new HttpException("Product not found`", HttpStatus.NOT_FOUND);
        }

        Product activeProduct = objectMapper.convertValue(activeProducts.get(0),
                new TypeReference<Product>() {

                });

        return activeProduct;
    }

    public Product getOneById(Connection connection, Long id) throws Exception {
        List<DataFilter> productDataFilters = new ArrayList<DataFilter>();

        productDataFilters.add(new DataFilter("p1", "p.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.LIKE,
                DataFormatTypeFilter.STRING,
                Optional.of(id)));

        List<Map<String, Object>> activeProducts = this.getAll(
                connection, productDataFilters,
                Optional.of(List.of()),
                Optional.of(List.of()));

        if (activeProducts.size() == 0) {
            throw new HttpException("Product not found`", HttpStatus.NOT_FOUND);
        }

        Product activeProduct = objectMapper.convertValue(activeProducts.get(0),
                new TypeReference<Product>() {

                });

        return activeProduct;
    }

    public Set<Product> getManyByIdsAndShopIds(Connection connection, Set<Long> ids, Set<Long> shopIds) throws Exception {
        List<DataFilter> productDataFilters = new ArrayList<DataFilter>();

        productDataFilters.add(new DataFilter("p1", "p.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.ANY,
                DataFormatTypeFilter.STRING,
                Optional.of(String.format(" p.id IN (%s) ",
                        ids.stream()
                                .map(id -> String
                                        .valueOf(id))
                                .collect(Collectors.joining(
                                        ", "))))));

        productDataFilters.add(new DataFilter("p2", "sh.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.ANY,
                DataFormatTypeFilter.STRING,
                Optional.of(String.format(" sh.id IN (%s) ",
                        shopIds.stream()
                                .map(id -> String
                                        .valueOf(id))
                                .collect(Collectors.joining(
                                        ", "))))));

        List<Map<String, Object>> activeProducts = this.getAll(connection, productDataFilters,
                Optional.of(List.of()),
                Optional.of(List.of()));

        Set<Product> result = objectMapper.convertValue(activeProducts,
                new TypeReference<Set<Product>>() {

                });
        return result;
    }

    public Long getCount(Connection connection, List<DataFilter> dataFilters) throws Exception {

        dataFilters.removeIf(
                v -> v.getDataTypeFilter() == DataTypeFilter.LIMIT || v.getDataTypeFilter() == DataTypeFilter.OFFSET);

        QueryBuilder queryBuilder = new QueryBuilder();

        queryBuilder
                .select(String.format(
                        "COUNT(DISTINCT p.id)"))
                .join("LEFT JOIN shop_products sp ON sp.product_id = p.id")
                .join("LEFT JOIN shops sh ON sh.id = sp.shop_id")
                .join("LEFT JOIN brands b ON b.id = p.brand_id")
                .join("LEFT JOIN categories c ON c.id = p.category_id")
                .join("LEFT JOIN types t ON t.id = p.type_id")
                .from("products p");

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

    public Map<String, Object> createOne(Connection connection, CreateProductDto inputDto) throws Exception {
        Long activeId = null;

        String sql = String.format("{CALL create_product(%s)}", IntStream.range(0, 10)
                .mapToObj(i -> "?").collect(Collectors.joining(",")));
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setObject(1, inputDto.getName());
            cs.setObject(2, inputDto.getOriginalMainImageFileName());
            cs.setObject(3, inputDto.getMainImagePath());
            cs.setObject(4, inputDto.getCategoryId());
            cs.setObject(5, inputDto.getTypeId());
            cs.setObject(6, inputDto.getBrandId());
            cs.setObject(7, inputDto.getDescription());
            cs.setObject(8, inputDto.getIsDeleted());
            cs.setObject(9,
                    inputDto.getShopIds().size() > 0
                            ? String.join(", ", inputDto.getShopIds().stream().map(v -> v.toString()).toList())
                            : null);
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

        dataFilters.add(new DataFilter("feid", "p.id",
                DataTypeFilter.FILTER,
                DataOperatorTypeFilter.EQUAL,
                DataFormatTypeFilter.STRING, Optional.of(activeId)));

        List<Map<String, Object>> data = this.getAll(connection, dataFilters, Optional.of(List.of()),
                Optional.of(List.of()));

        return data.size() > 0 ? data.get(0) : null;
    }

    public Map<String, Object> updateOne(Connection connection, Long inputId, UpdateProductDto inputDto)
            throws Exception {

        Long activeId = null;

        String sql = String.format("{CALL update_product(%s)}", IntStream.range(0, 16)
                .mapToObj(i -> "?").collect(Collectors.joining(",")));
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setObject(1, inputId);
            cs.setObject(2, inputDto.getName());
            cs.setObject(3, inputDto.getOriginalMainImageFileName());
            cs.setObject(4, inputDto.getMainImagePath());
            cs.setObject(5, inputDto.getCategoryId());
            cs.setObject(6, inputDto.getTypeId());
            cs.setObject(7, inputDto.getBrandId());
            cs.setObject(8, inputDto.getDescription());
            cs.setObject(9, inputDto.getIsDeleted());
            cs.setObject(10, inputDto.getShopIds().size() > 0
                    ? String.join(", ", inputDto.getShopIds().stream().map(v -> v.toString()).toList())
                    : null);
            cs.setObject(11, inputDto.getClearShops());
            cs.setObject(12, inputDto.getClearDescription());
            cs.setObject(13, inputDto.getClearOriginalMainImageFileName());
            cs.setObject(14, inputDto.getClearMainImagePath());
            cs.setObject(15, inputDto.getClearBrand());
            cs.registerOutParameter(16, Types.BIGINT);

            Boolean hasRS = cs.execute();

            activeId = cs.getLong(16);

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

        dataFilters.add(new DataFilter("feid", "p.id",
                DataTypeFilter.FILTER,
                DataOperatorTypeFilter.EQUAL,
                DataFormatTypeFilter.STRING, Optional.of(activeId)));

        List<Map<String, Object>> data = this.getAll(connection, dataFilters, Optional.of(List.of()),
                Optional.of(List.of()));

        return data.size() > 0 ? data.get(0) : null;
    }

    public void deleteMany(Connection connection, List<Long> inputIds) throws Exception {

        String sql = "UPDATE products SET is_deleted = ? WHERE id = ?";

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

    public void clearManyMainImage(Connection connection, Set<Long> inputIds) throws Exception {

        String sql = "UPDATE products SET main_image_path = ?, original_main_image_file_name WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            for (Long inputId : inputIds) {
                ps.setNull(1, Types.VARCHAR);
                ps.setNull(2, Types.VARCHAR);
                ps.setLong(3, inputId);
                ps.addBatch();

            }

            ps.executeBatch();

        } catch (Exception e) {
            throw e;
        }

    }

    public void deleteManyForever(Connection connection, Set<Long> ids) throws Exception {

        String sql = "DELETE FROM products WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            for (Long inputId : ids) {
                ps.setLong(1, inputId);
                ps.addBatch();
            }

            ps.executeBatch();

        } catch (Exception e) {
            throw e;
        }
    }
}

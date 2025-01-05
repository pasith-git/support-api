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
import com.pinpype.batman.dto.CreateCategoryDto;
import com.pinpype.batman.dto.UpdateCategoryDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataQueryFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.models.Brand;
import com.pinpype.batman.models.Category;
import com.pinpype.batman.models.projectors.ShopProjector;

@Service
public class CategoryService {

    @Autowired
    private ObjectMapper objectMapper;

    public List<Map<String, Object>> getAll(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields) throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();

        String[] mainColumns = List
                .of(ModelField.categoryFields)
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

        String queryMainColumns = new QueryStringBuilder().setPrefix("c").setColumn(mainColumns)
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
                .join("LEFT JOIN shop_categories sc ON sc.category_id = c.id")
                .join("LEFT JOIN shops sh ON sh.id = sc.shop_id")
                .groupBy("c.id")
                .from("categories c");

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

    public Category getOneByIdAndShopIds(Connection connection, Long id, Set<Long> shopIds) throws Exception {
        List<DataFilter> categoryDataFilters = new ArrayList<DataFilter>();

        categoryDataFilters.add(new DataFilter("c1", "c.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.LIKE,
                DataFormatTypeFilter.STRING,
                Optional.of(id)));

        categoryDataFilters.add(new DataFilter("c2", "sh.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.ANY,
                DataFormatTypeFilter.STRING,
                Optional.of(String.format(" sh.id IN (%s) ",
                        shopIds.stream().map(v -> v.toString()).collect(Collectors.joining(", "))))));

        List<Map<String, Object>> activeCategories = this.getAll(
                connection, categoryDataFilters,
                Optional.of(List.of()),
                Optional.of(List.of()));

        if (activeCategories.size() == 0) {
            throw new HttpException("Category not found`", HttpStatus.NOT_FOUND);
        }

        Category result = objectMapper.convertValue(activeCategories.get(0),
                new TypeReference<Category>() {

                });

        return result;
    }

    public Set<Category> getManyByIdsAndShopIds(Connection connection, Set<Long> ids, Set<Long> shopIds)
            throws Exception {

        List<DataFilter> categoryDataFilters = new ArrayList<DataFilter>();

        categoryDataFilters.add(new DataFilter("c1", "c.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.ANY,
                DataFormatTypeFilter.STRING,
                Optional.of(String.format(" c.id IN (%s) ",
                        ids.stream().map(v -> v.toString()).collect(Collectors.joining(", "))))));

        categoryDataFilters.add(new DataFilter("c2", "sh.id", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.ANY,
                DataFormatTypeFilter.STRING,
                Optional.of(String.format(" sh.id IN (%s) ",
                        shopIds.stream().map(v -> v.toString()).collect(Collectors.joining(", "))))));

        List<Map<String, Object>> activeCategories = this.getAll(
                connection, categoryDataFilters,
                Optional.of(List.of()),
                Optional.of(List.of()));

        Set<Category> result = objectMapper.convertValue(activeCategories,
                new TypeReference<Set<Category>>() {

                });

        return result;
    }

    public Long getCount(Connection connection, List<DataFilter> dataFilters) throws Exception {

        dataFilters.removeIf(
                v -> v.getDataTypeFilter() == DataTypeFilter.LIMIT || v.getDataTypeFilter() == DataTypeFilter.OFFSET);

        QueryBuilder queryBuilder = new QueryBuilder();

        queryBuilder
                .select(String.format(
                        "COUNT(DISTINCT c.id)"))
                .join("LEFT JOIN shop_categories sc ON sc.category_id = c.id")
                .join("LEFT JOIN shops sh ON sh.id = sc.shop_id")
                .from("categories c");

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

    public Map<String, Object> createOne(Connection connection, CreateCategoryDto inputDto) throws Exception {
        Long activeId = null;

        String sql = String.format("{CALL create_category(%s)}", IntStream.range(0, 5)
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

        dataFilters.add(new DataFilter("feid", "c.id",
                DataTypeFilter.FILTER,
                DataOperatorTypeFilter.EQUAL,
                DataFormatTypeFilter.STRING, Optional.of(activeId)));

        List<Map<String, Object>> data = this.getAll(connection, dataFilters, Optional.of(List.of()),
                Optional.of(List.of()));

        return data.size() > 0 ? data.get(0) : null;
    }

    public Map<String, Object> updateOne(Connection connection, Long inputId, UpdateCategoryDto inputDto)
            throws Exception {

        Long activeId = null;

        String sql = String.format("{CALL update_category(%s)}", IntStream.range(0, 8)
                .mapToObj(i -> "?").collect(Collectors.joining(",")));
        try (CallableStatement cs = connection.prepareCall(sql)) {
            connection.setAutoCommit(false);

            cs.setObject(1, inputId);
            cs.setObject(2, inputDto.getName());
            cs.setObject(3, inputDto.getDescription());
            cs.setObject(4, inputDto.getIsDeleted());
            cs.setObject(5,
                    inputDto.getShopIds().size() > 0
                            ? String.join(", ", inputDto.getShopIds().stream().map(v -> v.toString()).toList())
                            : null);
            cs.setObject(6, inputDto.getClearShops());
            cs.setObject(7, inputDto.getClearDescription());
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

        List<DataFilter> dataFilters = new ArrayList<DataFilter>();

        dataFilters.add(new DataFilter("feid", "c.id",
                DataTypeFilter.FILTER,
                DataOperatorTypeFilter.EQUAL,
                DataFormatTypeFilter.STRING, Optional.of(activeId)));

        List<Map<String, Object>> data = this.getAll(connection, dataFilters, Optional.of(List.of()),
                Optional.of(List.of()));

        return data.size() > 0 ? data.get(0) : null;
    }

    public void deleteMany(Connection connection, List<Long> inputIds) throws Exception {

        String sql = "UPDATE categories SET is_deleted = ? WHERE id = ?";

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

        String sql = "DELETE FROM categories WHERE id = ?";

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

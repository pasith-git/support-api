package com.pinpype.batman.services;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.Types;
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
import com.pinpype.batman.dto.CreateOrderDto;
import com.pinpype.batman.dto.UpdateOrderDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataQueryFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;

@Service
public class OrderService {

        @Autowired
        private ObjectMapper objectMapper;

        public List<Map<String, Object>> getAll(Connection connection, List<DataFilter> dataFilters,
                        Optional<List<String>> includeFields,
                        Optional<List<String>> excludeFields) throws Exception {
                List<Map<String, Object>> data = new ArrayList<>();

                String[] mainColumns = List
                                .of(ModelField.orderFields)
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

                String queryMainColumns = new QueryStringBuilder().setPrefix("o").setColumn(mainColumns)
                                .getQueryColumns();

                String[] brandFields = { "name", "description" };

                Boolean brandColumns = excludeFields.isPresent() ? !excludeFields.get().contains("brand")
                                : includeFields.isPresent() ? includeFields.get().contains("brand") : true;

                String queryBrandColumns = brandColumns ? "'brand', "
                                + new QueryStringBuilder().setPrefix("b").setColumn(brandFields)
                                                .getQueryJoinColumnSafetyAsJson()
                                : "";

                String[] typeFields = { "name", "description" };

                Boolean typeColumns = excludeFields.isPresent() ? !excludeFields.get().contains("type")
                                : includeFields.isPresent() ? includeFields.get().contains("type") : true;

                String queryTypeColumns = typeColumns ? "'type', "
                                + new QueryStringBuilder().setPrefix("t").setColumn(typeFields)
                                                .getQueryJoinColumnSafetyAsJson()
                                : "";

                String[] categoryFields = { "name", "description" };

                Boolean categoryColumns = excludeFields.isPresent() ? !excludeFields.get().contains("category")
                                : includeFields.isPresent() ? includeFields.get().contains("category") : true;

                String queryCategoryColumns = categoryColumns ? "'category', "
                                + new QueryStringBuilder().setPrefix("c").setColumn(categoryFields)
                                                .getQueryJoinColumnSafetyAsJson()
                                : "";

                String resultNestedProductColumns = String.join(", ",
                                List.of(queryCategoryColumns, queryTypeColumns, queryBrandColumns)
                                                .stream()
                                                .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

                String[] productFields = ModelField.productFields;

                Boolean productColumns = excludeFields.isPresent() ? !excludeFields.get().contains("product")
                                : includeFields.isPresent() ? includeFields.get().contains("product") : true;

                String queryProductColumns = productColumns ? "'product', "
                                + new QueryStringBuilder().setPrefix("p2").setColumn(productFields)
                                                .getQueryJoinColumnSafetyAsJson(resultNestedProductColumns)
                                : "";

                String[] sizeFields = {"name", "description"};

                Boolean sizeColumns = excludeFields.isPresent() ? !excludeFields.get().contains("size")
                                : includeFields.isPresent() ? includeFields.get().contains("size") : true;

                String querySizeColumns = sizeColumns ? "'size', "
                                + new QueryStringBuilder().setPrefix("sz").setColumn(sizeFields)
                                                .getQueryJoinColumnSafetyAsJson()
                                : "";


                String[] operateFields = {"username"};

                Boolean operateColumns = excludeFields.isPresent() ? !excludeFields.get().contains("operate")
                                : includeFields.isPresent() ? includeFields.get().contains("operate") : true;

                String queryOperateColumns = operateColumns ? "'operate', "
                                + new QueryStringBuilder().setPrefix("op").setColumn(operateFields)
                                                .getQueryJoinColumnSafetyAsJson()
                                : "";

                String[] productStockFields = ModelField.productStockFields;

                Boolean productStockColumns = excludeFields.isPresent()
                                ? !excludeFields.get().contains("product_stock")
                                : includeFields.isPresent() ? includeFields.get().contains("product_stock") : true;

                String queryProductStockColumns = productStockColumns ? "'product_stock', "
                                + (productColumns
                                                ? new QueryStringBuilder().setPrefix("ps2").setColumn(productStockFields)
                                                                .getQueryJoinColumnSafetyAsJson(
                                                                                queryProductColumns + ", " + querySizeColumns)
                                                : new QueryStringBuilder()
                                                                .setPrefix("ps2").setColumn(productStockFields)
                                                                .getQueryJoinColumnSafetyAsJson())
                                : "";

                String[] orderDetailFields = ModelField.orderDetailFields;

                Boolean orderDetailColumns = excludeFields.isPresent()
                                ? !excludeFields.get().contains("order_details")
                                : includeFields.isPresent() ? includeFields.get().contains("order_details") : true;

                QueryStringBuilder queryOrderDetailColumnsStringBuilder = new QueryStringBuilder()
                                .setPrefix("od2")
                                .setColumn(orderDetailFields);

                String resultSubscriptionTrackingColumns = String.join(", ",
                                List.of(queryOrderDetailColumnsStringBuilder.getQueryColumns(),
                                                queryProductStockColumns)
                                                .stream()
                                                .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

                QueryBuilder queryOrderDetailBuilder = new QueryBuilder();

                queryOrderDetailBuilder
                                .select(String.format(
                                                "JSON_ARRAYAGG(JSON_OBJECT(%s))",
                                                resultSubscriptionTrackingColumns))
                                .join("LEFT JOIN product_stocks ps2 ON ps2.id = od2.product_stock_id")
                                .join("LEFT JOIN products p2 ON p2.id = ps2.product_id")
                                .where("od2.order_id = od.order_id")
                                .from("order_details od2");

                String queryOrderDetailColumns = orderDetailColumns ? "'order_details', "
                                + (productStockColumns
                                                ? new QueryStringBuilder().setPrefix("od").setColumn(productStockFields)
                                                                .getQueryJoinColumnSafetyAsNestedJson(
                                                                                queryOrderDetailBuilder.build())
                                                : new QueryStringBuilder().setPrefix("od").setColumn(productStockFields)
                                                                .getQueryJoinColumnSafetyAsJsonArray())

                                : "";

                String resultColumns = String.join(", ",
                                List.of(queryMainColumns, queryOrderDetailColumns, queryOperateColumns).stream()
                                                .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

                QueryBuilder queryBuilder = new QueryBuilder();

                queryBuilder
                                .select(String.format(
                                                "JSON_OBJECT(%s)",
                                                resultColumns))
                                .join("LEFT JOIN order_details od ON od.order_id = o.id")
                                .join("LEFT JOIN product_stocks ps ON ps.id = od.product_stock_id")
                                .join("LEFT JOIN products p ON p.id = ps.product_id")
                                .join("LEFT JOIN categories c ON c.id = p.category_id")
                                .join("LEFT JOIN types t ON t.id = p.type_id")
                                .join("LEFT JOIN brands b ON b.id = p.brand_id")
                                .join("LEFT JOIN shops sh ON sh.id = ps.shop_id")
                                .join("LEFT JOIN sizes sz ON sz.id = ps.size_id")
                                .join("LEFT JOIN users op ON op.id = o.operated_id")
                                .groupBy("o.id")
                                .from("orders o");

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

        public Long getCount(Connection connection, List<DataFilter> dataFilters) throws Exception {

                dataFilters.removeIf(
                                v -> v.getDataTypeFilter() == DataTypeFilter.LIMIT
                                                || v.getDataTypeFilter() == DataTypeFilter.OFFSET);

                QueryBuilder queryBuilder = new QueryBuilder();

                queryBuilder
                                .select(String.format(
                                                "COUNT(DISTINCT o.id)"))
                                .join("LEFT JOIN order_details od ON od.order_id = o.id")
                                .join("LEFT JOIN product_stocks ps ON ps.id = od.product_stock_id")
                                .join("LEFT JOIN products p ON p.id = ps.product_id")
                                .join("LEFT JOIN categories c ON c.id = p.category_id")
                                .join("LEFT JOIN types t ON t.id = p.type_id")
                                .join("LEFT JOIN brands b ON b.id = p.brand_id")
                                .join("LEFT JOIN shops sh ON sh.id = ps.shop_id")
                                .join("LEFT JOIN sizes sz ON sz.id = ps.size_id")
                                .join("LEFT JOIN users op ON op.id = o.operated_id")
                                .from("orders o");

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

        public Map<String, Object> createOne(Connection connection, CreateOrderDto inputDto) throws Exception {
                Long activeId = null;

                String sql = String.format("{CALL create_order(%s)}", IntStream.range(0, 14)
                                .mapToObj(i -> "?").collect(Collectors.joining(",")));
                try (CallableStatement cs = connection.prepareCall(sql)) {
                        connection.setAutoCommit(false);

                        cs.setObject(1, inputDto.getOrderRef());
                        cs.setObject(2, inputDto.getTotalPrice());
                        cs.setObject(3, inputDto.getDescription());
                        cs.setObject(4, inputDto.getStatus());
                        cs.setObject(5, inputDto.getPaymentType());
                        cs.setObject(6, inputDto.getReceivedAmount());
                        cs.setObject(7, inputDto.getOperatedAt() != null
                                        ? Timestamp.valueOf(DateHelper
                                                        .convertStringToLocalDateTime(inputDto.getOperatedAt(),
                                                                        DateHelper.DATE_TIME))
                                        : null);
                        cs.setObject(8, inputDto.getOperatedId());
                        cs.setObject(9, inputDto.getCustomerId());
                        cs.setObject(10, inputDto.getVatId());
                        cs.setObject(11, inputDto.getIsDeleted());
                        cs.setObject(12,
                                        inputDto.getOrderDetails().size() > 0
                                                        ? objectMapper.writeValueAsString(inputDto.getOrderDetails())
                                                        : null);
                        cs.setObject(13, inputDto.getTotalPriceWithVat());
                        cs.registerOutParameter(14, Types.BIGINT);

                        Boolean hasRS = cs.execute();

                        activeId = cs.getLong(14);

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

                dataFilters.add(new DataFilter("feid", "o.id",
                                DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.STRING, Optional.of(activeId)));

                List<Map<String, Object>> data = this.getAll(connection, dataFilters, Optional.of(List.of()),
                                Optional.of(List.of()));

                return data.size() > 0 ? data.get(0) : null;
        }

        public Map<String, Object> updateOne(Connection connection, Long inputId, UpdateOrderDto inputDto)
                        throws Exception {

                Long activeId = null;

                String sql = String.format("{CALL update_order(%s)}", IntStream.range(0, 23)
                                .mapToObj(i -> "?").collect(Collectors.joining(",")));
                try (CallableStatement cs = connection.prepareCall(sql)) {
                        connection.setAutoCommit(false);

                        cs.setObject(1, inputId);
                        cs.setObject(2, inputDto.getOrderRef());
                        cs.setObject(3, inputDto.getTotalPrice());
                        cs.setObject(4, inputDto.getDescription());
                        cs.setObject(5, inputDto.getStatus());
                        cs.setObject(6, inputDto.getPaymentType());
                        cs.setObject(7, inputDto.getReceivedAmount());
                        cs.setObject(8, inputDto.getOperatedAt() != null
                                        ? Timestamp.valueOf(DateHelper
                                                        .convertStringToLocalDateTime(inputDto.getOperatedAt(),
                                                                        DateHelper.DATE_TIME))
                                        : null);
                        cs.setObject(9, inputDto.getOperatedId());
                        cs.setObject(10, inputDto.getCustomerId());
                        cs.setObject(11, inputDto.getVatId());
                        cs.setObject(12, inputDto.getIsDeleted());
                        cs.setObject(13, inputDto.getClearDescription());
                        cs.setObject(14, inputDto.getClearPaymentType());
                        cs.setObject(15, inputDto.getClearReceivedAmount());
                        cs.setObject(16, inputDto.getClearOperatedAt());
                        cs.setObject(17, inputDto.getClearOperated());
                        cs.setObject(18, inputDto.getClearCustomer());
                        cs.setObject(19, inputDto.getClearVat());
                        cs.setObject(20, inputDto.getTotalPriceWithVat());
                        cs.setObject(21, inputDto.getClearTotalPriceWithVat());
                        cs.setObject(22,
                        inputDto.getOrderDetails().size() > 0
                                        ? objectMapper.writeValueAsString(inputDto.getOrderDetails())
                                        : null);

                        cs.registerOutParameter(23, Types.BIGINT);

                        Boolean hasRS = cs.execute();

                        activeId = cs.getLong(23);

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

                dataFilters.add(new DataFilter("feid", "o.id",
                                DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.STRING, Optional.of(activeId)));

                List<Map<String, Object>> data = this.getAll(connection, dataFilters, Optional.of(List.of()),
                                Optional.of(List.of()));

                return data.size() > 0 ? data.get(0) : null;
        }

        public void deleteMany(Connection connection, List<Long> inputIds) throws Exception {

                String sql = "UPDATE orders SET is_deleted = ? WHERE id = ?";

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

                String sql = "DELETE FROM orders WHERE id = ?";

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

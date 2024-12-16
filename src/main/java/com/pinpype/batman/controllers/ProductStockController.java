package com.pinpype.batman.controllers;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pinpype.batman.aspect.WithAuthentication;
import com.pinpype.batman.builders.ResponseBuilder;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.dto.CreateProductStockDto;
import com.pinpype.batman.dto.UpdateProductStockDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.helpers.query.SeperatorFilter;
import com.pinpype.batman.models.RoleAccessor;
import com.pinpype.batman.models.Session;
import com.pinpype.batman.models.projectors.CheckPointProjector;
import com.pinpype.batman.models.projectors.ShopProjector;
import com.pinpype.batman.services.ProductService;
import com.pinpype.batman.services.ProductStockService;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController()
@RequestMapping("${api-prefix}/product-stocks")
@Validated
public class ProductStockController {

        @Autowired
        private HikariConnector hikariConnector;

        @Autowired
        private ProductStockService roleService;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private ProductService productService;

        @GetMapping("/{activeSubscriptionTrackingId}")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request, HttpServletResponse response,
                        @PathVariable Long activeSubscriptionTrackingId,
                        @RequestParam(name = "filter_global", required = false) Optional<String> filterGlobal,
                        @RequestParam(name = "filter_like_by_price", required = false) Optional<String> filterLikeByPrice,
                        @RequestParam(name = "filter_like_by_description", required = false) Optional<String> filterLikeByDescription,
                        @RequestParam(name = "filter_date_time_between_by_created_at", required = false) Optional<String> filterDateTimeBetweenByCreatedAt,
                        @RequestParam(name = "filter_date_between_by_created_at", required = false) Optional<String> filterDateBetweenByCreatedAt,
                        @RequestParam(name = "filter_time_between_by_created_at", required = false) Optional<String> filterTimeBetweenByCreatedAt,
                        @RequestParam(name = "filter_date_time_between_by_updated_at", required = false) Optional<String> filterDateTimeBetweenByUpdatedAt,
                        @RequestParam(name = "filter_date_between_by_updated_at", required = false) Optional<String> filterDateBetweenByUpdatedAt,
                        @RequestParam(name = "filter_time_between_by_updated_at", required = false) Optional<String> filterTimeBetweenByUpdatedAt,
                        @RequestParam(name = "sort_by_price", required = false) Optional<String> sortByPrice,
                        @RequestParam(name = "sort_by_description", required = false) Optional<String> sortByDescription,
                        @RequestParam(name = "sort_by_created_at", required = false) Optional<String> sortByCreatedAt,
                        @RequestParam(name = "sort_by_updated_at", required = false) Optional<String> sortByUpdatedAt,
                        @RequestParam(name = "offset", required = false) Optional<String> offset,
                        @RequestParam(name = "limit", required = false) Optional<String> limit,
                        @RequestParam(name = "include_fields", required = false) Optional<List<String>> includeFields,
                        @RequestParam(name = "exclude_fields", required = false) Optional<List<String>> excludeFields)
                        throws Exception {

                List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                Session draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                                : new Session();

                CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                                new TypeReference<CheckPointProjector>() {
                                });

                if (!activeSession.getIsSuperadmin()) {

                        Set<ShopProjector> activeShops = activeSession
                                        .getIsActiveSubscriptionTracking(activeSubscriptionTrackingId).getShops();

                        if (activeShops
                                        .size() == 0) {
                                throw new HttpException("Shop doesn't exist", HttpStatus.NOT_FOUND);
                        }
                        dataFilters.add(new DataFilter("shid", "sh.id", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.ANY,
                                        DataFormatTypeFilter.STRING,
                                        Optional.of(String.format(" sh.id IN (%s) ",
                                                        activeShops.stream()
                                                                        .map(shop -> String.valueOf(shop.getId()))
                                                                        .collect(Collectors.joining(", "))))));
                }

                if (filterGlobal.isPresent()) {

                        dataFilters.add(new DataFilter("filter_global_like_by_price", "ps.price",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
                        dataFilters.add(new DataFilter("filter_global_like_by_description", "ps.description",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
                        dataFilters.add(new DataFilter("filter_global_like_by_created_at", "ps.created_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
                        dataFilters.add(new DataFilter("filter_global_like_by_updated_at", "ps.updated_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
                }

                if (filterLikeByPrice.isPresent()) {
                        dataFilters.add(new DataFilter("filter_like_by_price", "ps.price", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, filterLikeByPrice));
                }

                if (filterLikeByDescription.isPresent()) {
                        dataFilters.add(new DataFilter("filter_like_by_description", "ps.description",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, filterLikeByDescription));
                }

                if (filterDateTimeBetweenByCreatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_date_time_between_by_created_at", "ps.created_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.DATETIME, filterDateTimeBetweenByCreatedAt));
                }

                if (filterDateBetweenByCreatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_date_between_by_created_at", "ps.created_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.DATE, filterDateBetweenByCreatedAt));
                }

                if (filterTimeBetweenByCreatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_time_between_by_created_at", "ps.created_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.TIME, filterTimeBetweenByCreatedAt));
                }

                if (filterDateTimeBetweenByUpdatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_date_time_between_by_updated_at", "ps.updated_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.DATETIME, filterDateTimeBetweenByUpdatedAt));
                }

                if (filterDateBetweenByUpdatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_date_between_by_updated_at", "ps.updated_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.DATE, filterDateBetweenByUpdatedAt));
                }

                if (filterTimeBetweenByUpdatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_time_between_by_updated_at", "ps.updated_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.TIME, filterTimeBetweenByUpdatedAt));
                }

                if (sortByPrice.isPresent()) {
                        dataFilters.add(new DataFilter("sort_by_price", "ps.price", DataTypeFilter.SORT,
                                        sortByPrice));
                }

                if (sortByDescription.isPresent()) {
                        dataFilters.add(new DataFilter("sort_by_description", "ps.description", DataTypeFilter.SORT,
                                        sortByDescription));
                }

                if (sortByCreatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("sort_by_created_at", "ps.created_at", DataTypeFilter.SORT,
                                        sortByCreatedAt));
                }

                if (sortByUpdatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("sort_by_updated_at", "ps.updated_at", DataTypeFilter.SORT,
                                        sortByUpdatedAt));
                }

                if (limit.isPresent()) {
                        dataFilters.add(new DataFilter("limit", "limit", DataTypeFilter.LIMIT,
                                        limit));
                }

                if (offset.isPresent()) {
                        dataFilters.add(new DataFilter("offset", "offset", DataTypeFilter.OFFSET,
                                        offset));
                }

                HikariDataSource dataSource = hikariConnector.connect();
                Connection connection = null;
                try {
                        connection = dataSource.getConnection();
                        List<Map<String, Object>> data = this.roleService.getAll(connection, dataFilters, includeFields,
                                        excludeFields);

                        Long totalCount = roleService.getCount(connection, dataFilters);

                        response.addHeader("X-total-length", totalCount.toString());

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setData(data)
                                        .getResponse());

                } catch (Exception e) {
                        if (connection != null) {
                                try {
                                        connection.rollback();
                                        throw e;
                                } catch (SQLException rollbackEx) {
                                        rollbackEx.printStackTrace();
                                        throw e;
                                }
                        }
                        e.printStackTrace();
                        throw e;
                } finally {
                        if (connection != null) {
                                try {
                                        connection.close();
                                } catch (SQLException closeEx) {
                                        closeEx.printStackTrace();
                                }
                        }
                }

        }

        @PostMapping("/{activeSubscriptionTrackingId}")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> createOne(HttpServletRequest request, HttpServletResponse response,
                        @PathVariable Long activeSubscriptionTrackingId,
                        @Valid @RequestBody CreateProductStockDto createDto) throws Exception {

                Session draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                                : new Session();

                CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                                new TypeReference<CheckPointProjector>() {
                                });

                /*
                 * if (!activeSession.getIsSuperadmin()) {
                 * if (createDto.getShopIds().size() == 0) {
                 * throw new HttpException("Shop id is required", HttpStatus.BAD_REQUEST);
                 * }
                 * activeSession.getIsActiveShops(activeSubscriptionTrackingId,
                 * createDto.getShopIds());
                 * }
                 */

                HikariDataSource dataSource = hikariConnector.connect();
                Connection connection = null;
                try {
                        connection = dataSource.getConnection();

                        if (!activeSession.getIsSuperadmin()) {

                                Set<ShopProjector> activeShops = activeSession
                                                .getIsActiveSubscriptionTracking(activeSubscriptionTrackingId)
                                                .getShops();

                                if (activeShops
                                                .size() == 0) {
                                        throw new HttpException("Shop doesn't exist", HttpStatus.NOT_FOUND);
                                }

                                List<DataFilter> productDataFilters = new ArrayList<DataFilter>();

                                productDataFilters.add(new DataFilter("p1", "p.id", DataTypeFilter.FILTER,
                                                DataOperatorTypeFilter.LIKE,
                                                DataFormatTypeFilter.STRING, Optional.of(createDto.getProductId())));

                                productDataFilters.add(new DataFilter("p2", "sh.id", DataTypeFilter.FILTER,
                                                DataOperatorTypeFilter.ANY,
                                                DataFormatTypeFilter.STRING,
                                                Optional.of(String.format(" sh.id IN (%s) ",
                                                                activeShops.stream()
                                                                                .map(shop -> String
                                                                                                .valueOf(shop.getId()))
                                                                                .collect(Collectors.joining(", "))))));

                                List<Map<String, Object>> activeProducts = this.productService.getAll(
                                                connection, productDataFilters,
                                                Optional.of(List.of()),
                                                Optional.of(List.of()));

                                if (activeProducts.size() == 0) {
                                        throw new HttpException("Product not found`", HttpStatus.NOT_FOUND);
                                }
                        }

                        Map<String, Object> createdProductStock = this.roleService.createOne(connection, createDto);

                        connection.commit();

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.CREATED_SUCCESSFULLY)
                                        .setData(createdProductStock)
                                        .getResponse());

                } catch (Exception e) {
                        if (connection != null) {
                                try {
                                        connection.rollback();
                                        throw e;
                                } catch (SQLException rollbackEx) {
                                        rollbackEx.printStackTrace();
                                        throw e;
                                }
                        }
                        e.printStackTrace();
                        throw e;
                } finally {
                        if (connection != null) {
                                try {
                                        connection.close();
                                } catch (SQLException closeEx) {
                                        closeEx.printStackTrace();
                                }
                        }
                }

        }

        @PutMapping("/{id}/{activeSubscriptionTrackingId}")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> updateOne(HttpServletRequest request, @PathVariable Long id,
                        @PathVariable Long activeSubscriptionTrackingId,
                        @RequestBody UpdateProductStockDto updateDto) throws Exception {

                Session draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                                : new Session();

                CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                                new TypeReference<CheckPointProjector>() {
                                });

                /*
                 * if (updateDto.getShopIds().size() == 0) {
                 * if (!activeSession.getIsSuperadmin()) {
                 * if (updateDto.getShopIds().size() == 0) {
                 * throw new HttpException("Shop id is required", HttpStatus.BAD_REQUEST);
                 * }
                 * activeSession.getIsActiveShops(activeSubscriptionTrackingId,
                 * updateDto.getShopIds());
                 * }
                 * }
                 */

                HikariDataSource dataSource = hikariConnector.connect();
                Connection connection = null;
                try {
                        connection = dataSource.getConnection();

                        if (!activeSession.getIsSuperadmin()) {

                                if (updateDto.getProductId() != null) {
                                        Set<ShopProjector> activeShops = activeSession
                                                        .getIsActiveSubscriptionTracking(activeSubscriptionTrackingId)
                                                        .getShops();

                                        if (activeShops
                                                        .size() == 0) {
                                                throw new HttpException("Shop doesn't exist", HttpStatus.NOT_FOUND);
                                        }

                                        List<DataFilter> productDataFilters = new ArrayList<DataFilter>();

                                        productDataFilters.add(new DataFilter("p1", "p.id", DataTypeFilter.FILTER,
                                                        DataOperatorTypeFilter.LIKE,
                                                        DataFormatTypeFilter.STRING,
                                                        Optional.of(updateDto.getProductId())));

                                        productDataFilters.add(new DataFilter("p2", "sh.id", DataTypeFilter.FILTER,
                                                        DataOperatorTypeFilter.ANY,
                                                        DataFormatTypeFilter.STRING,
                                                        Optional.of(String.format(" sh.id IN (%s) ",
                                                                        activeShops.stream()
                                                                                        .map(shop -> String
                                                                                                        .valueOf(shop.getId()))
                                                                                        .collect(Collectors.joining(
                                                                                                        ", "))))));

                                        List<Map<String, Object>> activeProducts = this.productService.getAll(
                                                        connection, productDataFilters,
                                                        Optional.of(List.of()),
                                                        Optional.of(List.of()));

                                        if (activeProducts.size() == 0) {
                                                throw new HttpException("Product not found`", HttpStatus.NOT_FOUND);
                                        }
                                }

                        }

                        Map<String, Object> updatedProductStock = roleService.updateOne(connection, id, updateDto);

                        connection.commit();

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.UPDATED_SUCCESSFULLY)
                                        .setData(updatedProductStock)
                                        .getResponse());
                } catch (Exception e) {
                        if (connection != null) {
                                try {
                                        connection.rollback();
                                        throw e;
                                } catch (SQLException rollbackEx) {
                                        rollbackEx.printStackTrace();
                                        throw e;
                                }
                        }
                        e.printStackTrace();
                        throw e;
                } finally {
                        if (connection != null) {
                                try {
                                        connection.close();
                                } catch (SQLException closeEx) {
                                        closeEx.printStackTrace();
                                }
                        }
                }

        }

        @DeleteMapping("/forever")
        @WithAuthentication(roles = { RoleAccessor.SUPERADMIN })
        public ResponseEntity<Map<String, Object>> deleteManyForever(HttpServletRequest request,
                        @RequestParam(name = "id", required = true) List<Long> ids) throws Exception {
                HikariDataSource dataSource = hikariConnector.connect();
                Connection connection = null;
                try {
                        connection = dataSource.getConnection();
                        roleService.deleteManyForever(connection, ids);
                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.DELETED_SUCCESSFULLY)
                                        .getResponse());

                } catch (Exception e) {
                        if (connection != null) {
                                try {
                                        connection.rollback();
                                        throw e;
                                } catch (SQLException rollbackEx) {
                                        rollbackEx.printStackTrace();
                                        throw e;
                                }
                        }
                        e.printStackTrace();
                        throw e;
                } finally {
                        if (connection != null) {
                                try {
                                        connection.close();
                                } catch (SQLException closeEx) {
                                        closeEx.printStackTrace();
                                }
                        }
                }

        }

}
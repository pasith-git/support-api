package com.pinpype.batman.controllers;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pinpype.batman.aspect.WithAuthentication;
import com.pinpype.batman.builders.ResponseBuilder;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.helpers.query.SeperatorFilter;
import com.pinpype.batman.models.ProductStock;
import com.pinpype.batman.models.Session;
import com.pinpype.batman.models.projectors.CheckPointProjector;
import com.pinpype.batman.models.projectors.ShopProjector;
import com.pinpype.batman.models.projectors.SubscriptionTrackingProjector;
import com.pinpype.batman.services.BrandService;
import com.pinpype.batman.services.CategoryService;
import com.pinpype.batman.services.OrderService;
import com.pinpype.batman.services.ProductService;
import com.pinpype.batman.services.ProductStockService;
import com.pinpype.batman.services.TypeService;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController()
@RequestMapping("${api-prefix}/reports")
@Validated
public class ReportController {

    @Autowired
    private HikariConnector hikariConnector;

    @Autowired
    private BrandService brandService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductStockService productStockService;

    @Autowired
    private TypeService typeService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request, HttpServletResponse response,
            @RequestParam(name = "filter_equal_by_subscription_tracking_id", required = false) Optional<String> filterEqualBySubscriptionTrackingId,
            @RequestParam(name = "include_product_stock_fields", required = false) Optional<List<String>> includeProductStockFields,
            @RequestParam(name = "exclude_product_stock_fields", required = false) Optional<List<String>> excludeProductStockFields)
            throws Exception {

        List<DataFilter> dataFilters = new ArrayList<DataFilter>();
        List<DataFilter> orderFilters = new ArrayList<DataFilter>();

        Session draftSession = request.getAttribute("activeSession") != null
                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                : new Session();

        CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                new TypeReference<CheckPointProjector>() {
                });

        SubscriptionTrackingProjector activeSubscriptionTracking = activeSession
                .getIsActiveSubscriptionTracking(Long.parseLong(
                        filterEqualBySubscriptionTrackingId.get()));

        if (filterEqualBySubscriptionTrackingId.isPresent()) {
            try {
                if (!activeSession.getIsSuperadmin()) {
                    Set<ShopProjector> activeShops = activeSession
                            .getIsActiveSubscriptionTracking(Long.parseLong(filterEqualBySubscriptionTrackingId.get()))
                            .getShops();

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

                    orderFilters.add(new DataFilter("opstid", "op.subscription_tracking_id", DataTypeFilter.FILTER,
                            DataOperatorTypeFilter.EQUAL,
                            DataFormatTypeFilter.NUMBER, Optional.of(activeSubscriptionTracking.getId())));
                }
            } catch (Exception e) {
                throw new HttpException("Subscription tracking id is invalid number format", HttpStatus.BAD_REQUEST);
            }

        }

        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            Map<String, Object> data = new LinkedHashMap<>();

            List<Map<String, Object>> orderData = new ArrayList<>();

            Long totalBrandCount = 0L;
            Long totalCategoryCount = 0L;
            Long totalProductCount = 0L;
            Long totalTypeCount = 0L;
            Long totalOrderCount = 0L;

            if (filterEqualBySubscriptionTrackingId.isPresent() || activeSession.getIsSuperadmin()) {
                orderData = this.orderService.getAll(connection, orderFilters, includeProductStockFields,
                        excludeProductStockFields);
                totalBrandCount = brandService.getCount(connection, dataFilters);
                totalCategoryCount = categoryService.getCount(connection, dataFilters);
                totalProductCount = productService.getCount(connection, dataFilters);
                totalTypeCount = typeService.getCount(connection, dataFilters);
                totalOrderCount = orderService.getCount(connection, orderFilters);
            }

            data.put("brand_total", totalBrandCount);
            data.put("type_total", totalTypeCount);
            data.put("category_total", totalCategoryCount);
            data.put("product_total", totalProductCount);
            data.put("order_data", orderData);
            data.put("order_total", totalOrderCount);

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

}
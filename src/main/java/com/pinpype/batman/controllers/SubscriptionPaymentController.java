package com.pinpype.batman.controllers;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

import com.pinpype.batman.aspect.WithAuthentication;
import com.pinpype.batman.builders.ResponseBuilder;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.dto.CreateSubscriptionPaymentDto;
import com.pinpype.batman.dto.UpdateSubscriptionPaymentDto;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.helpers.query.SeperatorFilter;
import com.pinpype.batman.models.RoleAccessor;
import com.pinpype.batman.models.SubscriptionPayment;
import com.pinpype.batman.services.SubscriptionPaymentService;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController()
@RequestMapping("${api-prefix}/subscription-payments")
@Validated
public class SubscriptionPaymentController {

        @Autowired
        private HikariConnector hikariConnector;

        @Autowired
        private SubscriptionPaymentService subscriptionPaymentService;

        @GetMapping
        @WithAuthentication(roles = { RoleAccessor.SUPERADMIN })
        public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request, HttpServletResponse response,
                        @RequestParam(name = "filter_global", required = false) Optional<String> filterGlobal,
                        @RequestParam(name = "filter_like_by_amount_paid", required = false) Optional<String> filterLikeByAmountPaid,
                        @RequestParam(name = "filter_like_by_status", required = false) Optional<String> filterLikeByStatus,
                        @RequestParam(name = "filter_like_by_description", required = false) Optional<String> filterLikeByDescription,
                        @RequestParam(name = "filter_like_by_duration_in_days", required = false) Optional<String> filterLikeByDurationInDays,
                        @RequestParam(name = "filter_date_time_between_by_created_at", required = false) Optional<String> filterDateTimeBetweenByCreatedAt,
                        @RequestParam(name = "filter_date_between_by_created_at", required = false) Optional<String> filterDateBetweenByCreatedAt,
                        @RequestParam(name = "filter_time_between_by_created_at", required = false) Optional<String> filterTimeBetweenByCreatedAt,
                        @RequestParam(name = "filter_date_time_between_by_updated_at", required = false) Optional<String> filterDateTimeBetweenByUpdatedAt,
                        @RequestParam(name = "filter_date_between_by_updated_at", required = false) Optional<String> filterDateBetweenByUpdatedAt,
                        @RequestParam(name = "filter_time_between_by_updated_at", required = false) Optional<String> filterTimeBetweenByUpdatedAt,
                        @RequestParam(name = "sort_by_amount_paid", required = false) Optional<String> sortByAmountPaid,
                        @RequestParam(name = "sort_by_status", required = false) Optional<String> sortByStatus,
                        @RequestParam(name = "sort_by_description", required = false) Optional<String> sortByDescription,
                        @RequestParam(name = "sort_by_created_at", required = false) Optional<String> sortByCreatedAt,
                        @RequestParam(name = "sort_by_updated_at", required = false) Optional<String> sortByUpdatedAt,
                        @RequestParam(name = "offset", required = false) Optional<String> offset,
                        @RequestParam(name = "limit", required = false) Optional<String> limit,
                        @RequestParam(name = "include_fields", required = false) Optional<List<String>> includeFields,
                        @RequestParam(name = "exclude_fields", required = false) Optional<List<String>> excludeFields)
                        throws Exception {

                List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                if (filterGlobal.isPresent()) {

                        dataFilters.add(new DataFilter("filter_global_like_by_amount_paid", "sp.amount_paid",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
                        dataFilters.add(new DataFilter("filter_global_like_by_status", "sp.status",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
                        dataFilters.add(new DataFilter("filter_global_like_by_description", "sp.description",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
                        dataFilters.add(new DataFilter("filter_global_like_by_created_at", "sp.created_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
                        dataFilters.add(new DataFilter("filter_global_like_by_updated_at", "sp.updated_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
                }

                if (filterLikeByAmountPaid.isPresent()) {
                        dataFilters.add(new DataFilter("filter_like_by_amount_paid", "sp.amount_paid",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, filterLikeByAmountPaid));
                }

                if (filterLikeByStatus.isPresent()) {
                        dataFilters.add(new DataFilter("filter_like_by_status", "sp.status",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, filterLikeByStatus));
                }

                if (filterLikeByDescription.isPresent()) {
                        dataFilters.add(new DataFilter("filter_like_by_description", "sp.description",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, filterLikeByDescription));
                }

                if (filterDateTimeBetweenByCreatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_date_time_between_by_created_at", "sp.created_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.DATETIME, filterDateTimeBetweenByCreatedAt));
                }

                if (filterDateBetweenByCreatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_date_between_by_created_at", "sp.created_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.DATE, filterDateBetweenByCreatedAt));
                }

                if (filterTimeBetweenByCreatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_time_between_by_created_at", "sp.created_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.TIME, filterTimeBetweenByCreatedAt));
                }

                if (filterDateTimeBetweenByUpdatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_date_time_between_by_updated_at", "sp.updated_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.DATETIME, filterDateTimeBetweenByUpdatedAt));
                }

                if (filterDateBetweenByUpdatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_date_between_by_updated_at", "sp.updated_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.DATE, filterDateBetweenByUpdatedAt));
                }

                if (filterTimeBetweenByUpdatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_time_between_by_updated_at", "sp.updated_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.TIME, filterTimeBetweenByUpdatedAt));
                }

                if (sortByAmountPaid.isPresent()) {
                        dataFilters.add(new DataFilter("sort_by_amount_paid", "sp.amount_paid", DataTypeFilter.SORT,
                                        sortByAmountPaid));
                }

                if (sortByStatus.isPresent()) {
                        dataFilters.add(new DataFilter("sort_by_status", "sp.status", DataTypeFilter.SORT,
                                        sortByStatus));
                }

                if (sortByDescription.isPresent()) {
                        dataFilters.add(new DataFilter("sort_by_description", "sp.description", DataTypeFilter.SORT,
                                        sortByDescription));
                }

                if (sortByCreatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("sort_by_created_at", "sp.created_at", DataTypeFilter.SORT,
                                        sortByCreatedAt));
                }

                if (sortByUpdatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("sort_by_updated_at", "sp.updated_at", DataTypeFilter.SORT,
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
                        List<Map<String, Object>> data = this.subscriptionPaymentService.getAll(connection, dataFilters,
                                        includeFields,
                                        excludeFields);

                        Long totalCount = subscriptionPaymentService.getCount(connection, dataFilters);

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

        @PostMapping
        @WithAuthentication(roles = { RoleAccessor.SUPERADMIN })
        public ResponseEntity<Map<String, Object>> createOne(HttpServletRequest request, HttpServletResponse response,
                        @Valid @RequestBody CreateSubscriptionPaymentDto createDto) throws Exception {
                HikariDataSource dataSource = hikariConnector.connect();
                Connection connection = null;
                try {
                        connection = dataSource.getConnection();
                        SubscriptionPayment createdSubscriptionPayment = this.subscriptionPaymentService
                                        .createOne(connection, createDto);

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.CREATED_SUCCESSFULLY)
                                        .setData(createdSubscriptionPayment.getDynamicProperties())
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

        @PutMapping("/{id}")
        @WithAuthentication(roles = { RoleAccessor.SUPERADMIN })
        public ResponseEntity<Map<String, Object>> updateOne(HttpServletRequest request, @PathVariable Long id,
                        @RequestBody UpdateSubscriptionPaymentDto updateSubscriptionPaymentDto) throws Exception {
                HikariDataSource dataSource = hikariConnector.connect();
                Connection connection = null;
                try {
                        connection = dataSource.getConnection();

                        SubscriptionPayment data = subscriptionPaymentService.updateOne(connection, id,
                                        updateSubscriptionPaymentDto);
                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.UPDATED_SUCCESSFULLY)
                                        .setData(data.getDynamicProperties())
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
                        subscriptionPaymentService.deleteManyForever(connection, ids);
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
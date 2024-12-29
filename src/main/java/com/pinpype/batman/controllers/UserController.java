package com.pinpype.batman.controllers;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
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
import com.pinpype.batman.dto.CreateUserDto;
import com.pinpype.batman.dto.UpdateSubscriptionTrackingDto;
import com.pinpype.batman.dto.UpdateUserDto;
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
import com.pinpype.batman.models.projectors.SubscriptionTrackingProjector;
import com.pinpype.batman.services.SubscriptionPaymentService;
import com.pinpype.batman.services.SubscriptionPlanService;
import com.pinpype.batman.services.SubscriptionTrackingService;
import com.pinpype.batman.services.UserService;
import com.pinpype.batman.services.WalletService;
import com.pinpype.batman.services.WalletTransactionService;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController()
@RequestMapping("${api-prefix}/users")
@Validated
public class UserController {

        private static final Logger logger = LogManager.getLogger(UserController.class);

        @Autowired
        private HikariConnector hikariConnector;

        @Autowired
        private UserService userService;

        @Autowired
        private WalletService walletService;

        @Autowired
        private WalletTransactionService walletTransactionService;

        @Autowired
        private SubscriptionPaymentService subscriptionPaymentService;

        @Autowired
        private SubscriptionPlanService subscriptionPlanService;

        @Autowired
        private SubscriptionTrackingService subscriptionTrackingService;

        @Autowired
        private ObjectMapper objectMapper;

        @GetMapping
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request, HttpServletResponse response,
                        @RequestParam(name = "filter_equal_by_subscription_tracking_id", required = false) Optional<String> filterEqualBySubscriptionTrackingId,
                        @RequestParam(name = "filter_equal_by_id", required = false) Optional<String> filterEqualById,
                        @RequestParam(name = "filter_global", required = false) Optional<String> filterGlobal,
                        @RequestParam(name = "filter_like_by_username", required = false) Optional<String> filterLikeByUsername,
                        @RequestParam(name = "filter_like_by_email", required = false) Optional<String> filterLikeByEmail,
                        @RequestParam(name = "filter_date_time_between_by_created_at", required = false) Optional<String> filterDateTimeBetweenByCreatedAt,
                        @RequestParam(name = "filter_date_between_by_created_at", required = false) Optional<String> filterDateBetweenByCreatedAt,
                        @RequestParam(name = "filter_time_between_by_created_at", required = false) Optional<String> filterTimeBetweenByCreatedAt,
                        @RequestParam(name = "filter_date_time_between_by_updated_at", required = false) Optional<String> filterDateTimeBetweenByUpdatedAt,
                        @RequestParam(name = "filter_date_between_by_updated_at", required = false) Optional<String> filterDateBetweenByUpdatedAt,
                        @RequestParam(name = "filter_time_between_by_updated_at", required = false) Optional<String> filterTimeBetweenByUpdatedAt,
                        @RequestParam(name = "sort_by_username", required = false) Optional<String> sortByUsername,
                        @RequestParam(name = "sort_by_email", required = false) Optional<String> sortByEmail,
                        @RequestParam(name = "sort_by_created_at", required = false) Optional<String> sortByCreatedAt,
                        @RequestParam(name = "sort_by_updated_at", required = false) Optional<String> sortByUpdatedAt,
                        @RequestParam(name = "offset", required = false) Optional<String> offset,
                        @RequestParam(name = "limit", required = false) Optional<String> limit,
                        @RequestParam(name = "include_fields", required = false) Optional<List<String>> includeFields,
                        @RequestParam(name = "exclude_fields", required = false) Optional<List<String>> excludeFields)
                        throws Exception {

                Session draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                                : new Session();

                CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                                new TypeReference<CheckPointProjector>() {
                                });

                List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                if (filterGlobal.isPresent()) {

                        dataFilters.add(new DataFilter("filter_global_like_by_email", "u.email",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
                        dataFilters.add(new DataFilter("filter_global_like_by_username", "u.username",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
                        dataFilters.add(new DataFilter("filter_global_like_by_created_at", "u.updated_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
                        dataFilters.add(new DataFilter("filter_global_like_by_created_at", "u.updated_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));

                }

                if (filterEqualBySubscriptionTrackingId.isPresent()) {
                        dataFilters.add(new DataFilter("festid", "u.subscription_tracking_id", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.STRING, filterEqualBySubscriptionTrackingId));
                }

                if (filterEqualById.isPresent()) {
                        dataFilters.add(new DataFilter("filter_equal_by_id", "u.id", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.STRING, filterEqualById));
                }

                if (filterLikeByEmail.isPresent()) {
                        dataFilters.add(new DataFilter("filter_like_by_email", "u.email", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, filterLikeByEmail));
                }

                if (filterLikeByUsername.isPresent()) {
                        dataFilters.add(new DataFilter("filter_like_by_username", "u.username",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.IN,
                                        DataFormatTypeFilter.STRING, filterLikeByUsername));
                }

                if (filterDateTimeBetweenByCreatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_date_time_between_by_created_at", "u.created_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.DATETIME, filterDateTimeBetweenByCreatedAt));
                }

                if (filterDateBetweenByCreatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_date_between_by_created_at", "u.created_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.DATE, filterDateBetweenByCreatedAt));
                }

                if (filterTimeBetweenByCreatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_time_between_by_created_at", "u.created_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.TIME, filterTimeBetweenByCreatedAt));
                }

                if (filterDateTimeBetweenByUpdatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_date_time_between_by_updated_at", "u.updated_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.DATETIME, filterDateTimeBetweenByUpdatedAt));
                }

                if (filterDateBetweenByUpdatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_date_between_by_updated_at", "u.updated_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.DATE, filterDateBetweenByUpdatedAt));
                }

                if (filterTimeBetweenByUpdatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_time_between_by_updated_at", "u.updated_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.TIME, filterTimeBetweenByUpdatedAt));
                }

                if (sortByUsername.isPresent()) {
                        dataFilters.add(new DataFilter("sort_by_username", "u.username", DataTypeFilter.SORT,
                                        sortByUsername));
                }

                if (sortByEmail.isPresent()) {
                        dataFilters.add(new DataFilter("sort_by_email", "u.email", DataTypeFilter.SORT,
                                        sortByEmail));
                }

                if (sortByCreatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("sort_by_created_at", "u.created_at", DataTypeFilter.SORT,
                                        sortByCreatedAt));
                }

                if (sortByUpdatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("sort_by_updated_at", "u.updated_at", DataTypeFilter.SORT,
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

                List<String> excludeFieldList = new ArrayList<>(List.of("password"));

                if (!activeSession.getIsSuperadmin()) {

                        excludeFieldList.add("roles");
                        excludeFieldList.add("is_deleted");
                        excludeFieldList.add("is_active");
                }

                try {
                        connection = dataSource.getConnection();
                        List<Map<String, Object>> data = new ArrayList<>();
                        Long totalCount = 0L;

                        if (filterEqualBySubscriptionTrackingId.isPresent() || activeSession.getIsSuperadmin()) {
                                data = this.userService.getAll(connection, dataFilters, includeFields,
                                                excludeFields.map(v -> {
                                                        v.addAll(excludeFieldList);
                                                        return v;
                                                }).or(() -> Optional.of(excludeFieldList)));
                                totalCount = userService.getCount(connection, dataFilters);
                        }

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
        public ResponseEntity<Map<String, Object>> createOne(HttpServletRequest request,
                        HttpServletResponse response,
                        @PathVariable Long activeSubscriptionTrackingId,
                        @Valid @RequestBody CreateUserDto createDto) throws Exception {

                Session draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                                : new Session();

                CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                                new TypeReference<CheckPointProjector>() {
                                });

                if (!activeSession.getIsSuperadmin()) {
                        SubscriptionTrackingProjector activeSubscriptionTracking = activeSession
                                        .getIsActiveSubscriptionTracking(activeSubscriptionTrackingId);

                        if ((activeSubscriptionTracking.getCurrentUserCount() + 1) > activeSubscriptionTracking
                                        .getUserLimit()) {
                                throw new HttpException("The user limit is exceeded", HttpStatus.CONFLICT);
                        }
                        createDto.setIsActive(true);
                        createDto.setSubscriptionTrackingId(activeSubscriptionTrackingId);
                }

                HikariDataSource dataSource = hikariConnector.connect();
                Connection connection = null;
                try {
                        connection = dataSource.getConnection();
                        connection.setAutoCommit(false);

                        Map<String, Object> createdUser = this.userService.createOne(connection, createDto);

                        UpdateSubscriptionTrackingDto updateSubscriptionTrackingDto = new UpdateSubscriptionTrackingDto();
                        updateSubscriptionTrackingDto.setCurrentUserCountAction("INCREASE");
                        updateSubscriptionTrackingDto.setCurrentUserCount(1);

                        this.subscriptionTrackingService.updateOne(connection, activeSubscriptionTrackingId,
                                        updateSubscriptionTrackingDto);

                        connection.commit();

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.CREATED_SUCCESSFULLY)
                                        .setData(createdUser)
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
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> updateOne(HttpServletRequest request, @PathVariable Long id,
                        @RequestBody UpdateUserDto updateDto) throws Exception {
                HikariDataSource dataSource = hikariConnector.connect();
                Connection connection = null;
                try {
                        connection = dataSource.getConnection();
                        Map<String, Object> user = userService.updateOne(connection, id, updateDto);

                        connection.commit();

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.UPDATED_SUCCESSFULLY)
                                        .setData(user)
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

        @DeleteMapping
        @WithAuthentication(roles = { RoleAccessor.SUPERADMIN })
        public ResponseEntity<Map<String, Object>> deleteMany(HttpServletRequest request,
                        @RequestParam(name = "id", required = true) List<Long> ids)
                        throws Exception {
                HikariDataSource dataSource = hikariConnector.connect();
                Connection connection = null;
                try {
                        connection = dataSource.getConnection();
                        userService.deleteMany(connection, ids, true);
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

        @DeleteMapping("/forever")
        @WithAuthentication(roles = { RoleAccessor.SUPERADMIN })
        public ResponseEntity<Map<String, Object>> deleteManyForever(HttpServletRequest request,
                        @RequestParam(name = "id", required = true) List<Long> ids) throws Exception {
                HikariDataSource dataSource = hikariConnector.connect();
                Connection connection = null;
                try {
                        connection = dataSource.getConnection();
                        userService.deleteManyForever(connection, ids);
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
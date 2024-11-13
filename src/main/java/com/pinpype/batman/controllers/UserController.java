package com.pinpype.batman.controllers;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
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

import com.pinpype.batman.aspect.WithAuthentication;
import com.pinpype.batman.builders.ResponseBuilder;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.dto.CreateSubscriptionPaymentDto;
import com.pinpype.batman.dto.CreateSubscriptionTrackingDto;
import com.pinpype.batman.dto.CreateUserDto;
import com.pinpype.batman.dto.CreateWalletTransactionDto;
import com.pinpype.batman.dto.SubscribePlanDto;
import com.pinpype.batman.dto.UpdateUserDto;
import com.pinpype.batman.dto.UpdateWalletAmountDto;
import com.pinpype.batman.dto.UpdateWalletDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.helpers.query.SeperatorFilter;
import com.pinpype.batman.models.RoleAccessor;
import com.pinpype.batman.models.Session;
import com.pinpype.batman.models.SubscriptionPayment;
import com.pinpype.batman.models.SubscriptionPaymentStatus;
import com.pinpype.batman.models.SubscriptionPlan;
import com.pinpype.batman.models.SubscriptionTrackingStatus;
import com.pinpype.batman.models.User;
import com.pinpype.batman.models.Wallet;
import com.pinpype.batman.models.WalletProcessType;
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

        @GetMapping("/test")
        public ResponseEntity<Map<String, Object>> getTest(HttpServletRequest request, HttpServletResponse response)
                        throws Exception {

                List<Object> data = this.userService.getTest();

                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setTimestamp()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setData(data)
                                .getResponse());
        }

        @PostMapping("/subscribe-plan")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> subscribePlan(HttpServletRequest request,
                        @RequestBody SubscribePlanDto subscribePlanDto) throws Exception {

                Session activeSession = request.getAttribute("activeSession") != null
                                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                                : new Session();

                HikariDataSource dataSource = hikariConnector.connect();
                Connection connection = null;
                try {
                        connection = dataSource.getConnection();
                        connection.setAutoCommit(false);

                        Wallet activeWallet = this.walletService.getByIdAndUserId(connection,
                                        subscribePlanDto.getWalletId(),
                                        activeSession.getUserId());

                        Boolean checkIfUserHasPlan = this.userService.checkIfUserHasPlan(connection, activeSession.getUserId());

                        if(checkIfUserHasPlan){
                                throw new HttpException("User is already subscribed", HttpStatus.BAD_REQUEST); 
                        }

                        if (activeWallet.getId() == null) {
                                throw new HttpException("Wallet Not found", HttpStatus.BAD_REQUEST);
                        }

                        if (!activeWallet.getIsActive()) {
                                throw new HttpException("Wallet is unactivated", HttpStatus.BAD_REQUEST);
                        }

                        SubscriptionPlan activePlan = this.subscriptionPlanService
                                        .getById(connection, subscribePlanDto.getPlanId());

                        if (activePlan.getId() == null) {
                                throw new HttpException("Plan Not found", HttpStatus.BAD_REQUEST);
                        }

                        if (activeWallet.getAmount().add(activePlan.getPrice())
                                        .compareTo(activePlan.getPrice()) == -1) {
                                throw new HttpException("Insufficient funds", HttpStatus.BAD_REQUEST);
                        }

                        CreateSubscriptionPaymentDto createSubscriptionPaymentDto = new CreateSubscriptionPaymentDto();

                        createSubscriptionPaymentDto.setSubscriptionPlanId(subscribePlanDto.getPlanId());
                        createSubscriptionPaymentDto.setAmountPaid(activePlan.getPrice());
                        createSubscriptionPaymentDto.setDescription("Paid a plan");
                        createSubscriptionPaymentDto.setStatus(SubscriptionPaymentStatus.NORMAL);
                        createSubscriptionPaymentDto.setUserId(activeSession.getUserId());

                        SubscriptionPayment activeSubscriptionPayment = this.subscriptionPaymentService
                                        .createOne(connection, createSubscriptionPaymentDto);

                        CreateSubscriptionTrackingDto createSubscriptionTrackingDto = new CreateSubscriptionTrackingDto();

                        createSubscriptionTrackingDto.setUserId(activeSession.getUserId());
                        createSubscriptionTrackingDto.setSubscriptionPaymentId(activeSubscriptionPayment.getId());
                        createSubscriptionTrackingDto.setAmountPaid(activePlan.getPrice());
                        createSubscriptionPaymentDto.setDescription("Paid a plan");
                        createSubscriptionTrackingDto.setStatus(SubscriptionTrackingStatus.ACTIVE);
                        createSubscriptionTrackingDto.setStartDate(OffsetDateTime.now(ZoneOffset.UTC));
                        createSubscriptionTrackingDto.setAutoRenew(false);
                        createSubscriptionTrackingDto.setEndDate(
                                        OffsetDateTime.now(ZoneOffset.UTC).plusDays(activePlan.getDurationInDays()));

                        this.subscriptionTrackingService.createOne(connection, createSubscriptionTrackingDto);

                        UpdateWalletDto updateWalletDto = new UpdateWalletDto();
                        updateWalletDto.setAction(WalletProcessType.DEDUCT.toString());
                        updateWalletDto.setAmount(activePlan.getPrice());

                        this.walletService.updateOne(connection, activeWallet.getId(), updateWalletDto);

                        CreateWalletTransactionDto createWalletTransactionDto = new CreateWalletTransactionDto();
                        createWalletTransactionDto.setWalletId(subscribePlanDto.getWalletId());
                        createWalletTransactionDto.setDescription("Paid a plan");
                        createWalletTransactionDto.setAmount(activePlan.getPrice());
                        createWalletTransactionDto.setTransactionType(WalletProcessType.DEDUCT);

                        this.walletTransactionService.createOne(connection, createWalletTransactionDto);

                        connection.commit();

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage("Paid a plan successfully")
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

        @GetMapping
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request, HttpServletResponse response,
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
                try {
                        connection = dataSource.getConnection();
                        List<Object> data = this.userService.getAll(connection, dataFilters, includeFields,
                                        excludeFields);

                        Long totalCount = userService.getCount(connection, dataFilters);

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
                        @Valid @RequestBody CreateUserDto createDto) throws Exception {
                HikariDataSource dataSource = hikariConnector.connect();
                Connection connection = null;
                try {
                        connection = dataSource.getConnection();
                        User createdUser = this.userService.createOne(connection, createDto);

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.CREATED_SUCCESSFULLY)
                                        .setData(createdUser.getDynamicProperties())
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
                        @RequestBody UpdateUserDto updateUserDto) throws Exception {
                HikariDataSource dataSource = hikariConnector.connect();
                Connection connection = null;
                try {
                        connection = dataSource.getConnection();
                        User user = userService.updateOne(connection, id, updateUserDto);
                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.UPDATED_SUCCESSFULLY)
                                        .setData(user.getDynamicProperties())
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

        @PostMapping("/restore")
        @WithAuthentication(roles = { RoleAccessor.SUPERADMIN })
        public ResponseEntity<Map<String, Object>> restoreMany(HttpServletRequest request,
                        @RequestParam(name = "id", required = true) List<Long> ids)
                        throws Exception {
                HikariDataSource dataSource = hikariConnector.connect();
                Connection connection = null;
                try {
                        connection = dataSource.getConnection();
                        userService.deleteMany(connection, ids, false);
                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.RESTORED_SUCCESSFULLY)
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
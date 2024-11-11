package com.pinpype.batman.controllers;

import java.sql.Connection;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pinpype.batman.aspect.WithAuthentication;
import com.pinpype.batman.builders.ResponseBuilder;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.dto.CreateSubscriptionPaymentDto;
import com.pinpype.batman.dto.CreateSubscriptionPlanDto;
import com.pinpype.batman.dto.CreateUserDto;
import com.pinpype.batman.dto.SubscribePlanDto;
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
import com.pinpype.batman.models.SubscriptionPaymentStatus;
import com.pinpype.batman.models.SubscriptionPlan;
import com.pinpype.batman.models.User;
import com.pinpype.batman.models.Wallet;
import com.pinpype.batman.services.SubscriptionPaymentService;
import com.pinpype.batman.services.SubscriptionPlanService;
import com.pinpype.batman.services.UserService;
import com.pinpype.batman.services.WalletService;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

@RestController()
@RequestMapping("${api-prefix}/users")
@Validated
public class UserController {

        private static final Logger logger = LogManager.getLogger(UserController.class);
        @Autowired
        private UserService userService;

        @Autowired
        private WalletService walletService;

        @Autowired
        private SubscriptionPaymentService subscriptionPaymentService;

        @Autowired
        private SubscriptionPlanService subscriptionPlanService;

        @Autowired
        private HikariConnector hikariConnector;

        @GetMapping("/test")
        public ResponseEntity<Map<String, Object>> getTest(HttpServletRequest request, HttpServletResponse response) throws Exception {

                List<Object> data = this.userService.getTest();

                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setTimestamp()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setData(data)
                                .getResponse());
        }


        @PutMapping("/subscribe-plan")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> subscribePlan(HttpServletRequest request, @PathVariable Long id,
                        @RequestBody SubscribePlanDto subscribePlanDto) throws Exception {
                HikariDataSource dataSource = hikariConnector.connect();

                try(Connection connection = dataSource.getConnection()) {
                        
                } catch (Exception e) {
                        throw e;
                }

                Session activeSession = request.getAttribute("activeSession") != null
                                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                                : new Session();

                Wallet activeWallet = this.walletService.getByIdAndUserId(subscribePlanDto.getWalletId(),
                                activeSession.getUserId());

                if (activeWallet.getId() == null) {
                        throw new HttpException("Wallet Not found", HttpStatus.BAD_REQUEST);
                }

                if (!activeWallet.getIsActive()) {
                        throw new HttpException("Wallet is unactivated", HttpStatus.BAD_REQUEST);
                }

                SubscriptionPlan activePlan = this.subscriptionPlanService.getById(subscribePlanDto.getPlanId());

                if (activePlan.getId() == null) {
                        throw new HttpException("Plan Not found", HttpStatus.BAD_REQUEST);
                }

                if (activeWallet.getAmount().compareTo(activePlan.getPrice()) == -1) {
                        throw new HttpException("Insufficient funds", HttpStatus.BAD_REQUEST);
                }

                CreateSubscriptionPaymentDto createSubscriptionPaymentDto = new CreateSubscriptionPaymentDto();

                createSubscriptionPaymentDto.setAmountPaid(activePlan.getPrice());
                createSubscriptionPaymentDto.setDescription("Paid a plan");
                createSubscriptionPaymentDto.setStatus(SubscriptionPaymentStatus.NORMAL);
                createSubscriptionPaymentDto.setUserId(activeSession.getUserId());

                this.subscriptionPaymentService.createOne(createSubscriptionPaymentDto);

                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setMessage("Paid a plan successfully")
                                .getResponse());
        }

        @GetMapping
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
                                        DataOperatorTypeFilter.LIKE,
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

                List<Object> data = this.userService.getAll(dataFilters, includeFields,
                                excludeFields);

                Long totalCount = userService.getCount(dataFilters);

                response.addHeader("X-total-length", totalCount.toString());

                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setTimestamp()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setData(data)
                                .getResponse());
        }

        @PostMapping
        @WithAuthentication(roles = { RoleAccessor.SUPERADMIN })
        public ResponseEntity<Map<String, Object>> createOne(HttpServletRequest request, HttpServletResponse response,
                        @Valid @RequestBody CreateUserDto createDto) throws Exception {

                User createdUser = this.userService.createOne(createDto);

                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setTimestamp()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setMessage(MessageHelper.CREATED_SUCCESSFULLY)
                                .setData(createdUser.getDynamicProperties())
                                .getResponse());
        }

        @PutMapping("/{id}")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> updateOne(HttpServletRequest request, @PathVariable Long id,
                        @RequestBody UpdateUserDto updateUserDto) throws Exception {
                User user = userService.updateOne(id, updateUserDto);
                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setMessage(MessageHelper.UPDATED_SUCCESSFULLY)
                                .setData(user.getDynamicProperties())
                                .getResponse());
        }

        @PostMapping("/restore")
        @WithAuthentication(roles = { RoleAccessor.SUPERADMIN })
        public ResponseEntity<Map<String, Object>> restoreMany(HttpServletRequest request,
                        @RequestParam(name = "id", required = true) List<Long> ids)
                        throws Exception {

                userService.deleteMany(ids, false);
                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setMessage(MessageHelper.RESTORED_SUCCESSFULLY)
                                .getResponse());
        }

        @DeleteMapping
        @WithAuthentication(roles = { RoleAccessor.SUPERADMIN })
        public ResponseEntity<Map<String, Object>> deleteMany(HttpServletRequest request,
                        @RequestParam(name = "id", required = true) List<Long> ids)
                        throws Exception {

                userService.deleteMany(ids, true);
                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setMessage(MessageHelper.DELETED_SUCCESSFULLY)
                                .getResponse());
        }

        @DeleteMapping("/forever")
        @WithAuthentication(roles = { RoleAccessor.SUPERADMIN })
        public ResponseEntity<Map<String, Object>> deleteManyForever(HttpServletRequest request,
                        @RequestParam(name = "id", required = true) List<Long> ids) throws Exception {

                userService.deleteManyForever(ids);
                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setMessage(MessageHelper.DELETED_SUCCESSFULLY)
                                .getResponse());
        }

}
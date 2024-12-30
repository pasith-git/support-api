package com.pinpype.batman.controllers;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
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
import com.pinpype.batman.configs.AppPropertiesConfig;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.dto.CreateShopDto;
import com.pinpype.batman.dto.UpdateShopDto;
import com.pinpype.batman.dto.UpdateSubscriptionTrackingDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.helpers.query.SeperatorFilter;
import com.pinpype.batman.models.RoleAccessor;
import com.pinpype.batman.models.Session;
import com.pinpype.batman.models.Shop;
import com.pinpype.batman.models.projectors.CheckPointProjector;
import com.pinpype.batman.models.projectors.ShopProjector;
import com.pinpype.batman.models.projectors.SubscriptionTrackingProjector;
import com.pinpype.batman.services.ShopService;
import com.pinpype.batman.services.SubscriptionTrackingService;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController()
@RequestMapping("${api-prefix}/shops")
@Validated
public class ShopController {

    @Autowired
    private HikariConnector hikariConnector;

    @Autowired
    private ShopService shopService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SubscriptionTrackingService subscriptionTrackingService;

    @Autowired
    private AppPropertiesConfig appProperties;

    @GetMapping
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request, HttpServletResponse response,
            @RequestParam(name = "filter_equal_by_subscription_tracking_id", required = false) Optional<String> filterEqualBySubscriptionTrackingId,
            @RequestParam(name = "filter_global", required = false) Optional<String> filterGlobal,
            @RequestParam(name = "filter_equal_by_is_active", required = false) Optional<String> filterEqualByIsActive,
            @RequestParam(name = "filter_like_by_name", required = false) Optional<String> filterLikeByName,
            @RequestParam(name = "filter_like_by_description", required = false) Optional<String> filterLikeByDescription,
            @RequestParam(name = "filter_like_by_address", required = false) Optional<String> filterLikeByAddress,
            @RequestParam(name = "filter_like_by_phone", required = false) Optional<String> filterLikeByPhone,
            @RequestParam(name = "filter_like_by_email", required = false) Optional<String> filterLikeByEmail,
            @RequestParam(name = "filter_like_by_website", required = false) Optional<String> filterLikeByWebsite,
            @RequestParam(name = "filter_date_time_between_by_created_at", required = false) Optional<String> filterDateTimeBetweenByCreatedAt,
            @RequestParam(name = "filter_date_between_by_created_at", required = false) Optional<String> filterDateBetweenByCreatedAt,
            @RequestParam(name = "filter_time_between_by_created_at", required = false) Optional<String> filterTimeBetweenByCreatedAt,
            @RequestParam(name = "filter_date_time_between_by_updated_at", required = false) Optional<String> filterDateTimeBetweenByUpdatedAt,
            @RequestParam(name = "filter_date_between_by_updated_at", required = false) Optional<String> filterDateBetweenByUpdatedAt,
            @RequestParam(name = "filter_time_between_by_updated_at", required = false) Optional<String> filterTimeBetweenByUpdatedAt,
            @RequestParam(name = "sort_by_name", required = false) Optional<String> sortByName,
            @RequestParam(name = "sort_like_by_description", required = false) Optional<String> sortByDescription,
            @RequestParam(name = "sort_like_by_address", required = false) Optional<String> sortByAddress,
            @RequestParam(name = "sort_like_by_phone", required = false) Optional<String> sortByPhone,
            @RequestParam(name = "sort_like_by_email", required = false) Optional<String> sortByEmail,
            @RequestParam(name = "filter_like_by_website", required = false) Optional<String> sortByWebsite,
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

        if (!activeSession.getIsSuperadmin()) {
            dataFilters.add(new DataFilter("feia", "s.is_active", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.EQUAL,
                    DataFormatTypeFilter.BOOLEAN, Optional.of(true)));
        }

        if (filterEqualBySubscriptionTrackingId.isPresent()) {
            dataFilters.add(new DataFilter("festi", "s.subscription_tracking_id", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.EQUAL,
                    DataFormatTypeFilter.STRING, filterEqualBySubscriptionTrackingId));
            try {
                if (!activeSession.getIsSuperadmin()) {
                    activeSession
                            .getIsActiveSubscriptionTracking(Long.parseLong(filterEqualBySubscriptionTrackingId.get()));
                }
            } catch (Exception e) {
                throw new HttpException("Subscription tracking id is invalid number format", HttpStatus.BAD_REQUEST);
            }

        }

        if (filterGlobal.isPresent()) {

            dataFilters.add(new DataFilter("filter_global_like_by_name", "s.name",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
            dataFilters.add(new DataFilter("fglad", "s.address",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
            dataFilters.add(new DataFilter("fglp", "s.phone",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
            dataFilters.add(new DataFilter("fgle", "s.email",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
            dataFilters.add(new DataFilter("fglw", "s.website",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
            dataFilters.add(new DataFilter("fgld", "s.description",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
            dataFilters.add(new DataFilter("filter_global_like_by_created_at", "s.created_at",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
            dataFilters.add(new DataFilter("filter_global_like_by_updated_at", "s.updated_at",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
        }

        if (filterLikeByName.isPresent()) {
            dataFilters.add(new DataFilter("filter_like_by_name", "s.name", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, filterLikeByName));
        }

        if (filterLikeByAddress.isPresent()) {
            dataFilters.add(new DataFilter("fla", "s.address", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, filterLikeByAddress));
        }

        if (filterLikeByPhone.isPresent()) {
            dataFilters.add(new DataFilter("feph", "s.phone", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, filterLikeByPhone));
        }

        if (filterLikeByEmail.isPresent()) {
            dataFilters.add(new DataFilter("flem", "s.email", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, filterLikeByEmail));
        }

        if (filterLikeByWebsite.isPresent()) {
            dataFilters.add(new DataFilter("fewb", "s.website", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, filterLikeByWebsite));
        }

        if (filterLikeByDescription.isPresent()) {
            dataFilters.add(new DataFilter("filter_like_by_description", "s.description",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, filterLikeByDescription));
        }

        if (filterDateTimeBetweenByCreatedAt.isPresent()) {
            dataFilters.add(new DataFilter("filter_date_time_between_by_created_at", "s.created_at",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.BETWEEN,
                    DataFormatTypeFilter.DATETIME, filterDateTimeBetweenByCreatedAt));
        }

        if (filterDateBetweenByCreatedAt.isPresent()) {
            dataFilters.add(new DataFilter("filter_date_between_by_created_at", "s.created_at",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.BETWEEN,
                    DataFormatTypeFilter.DATE, filterDateBetweenByCreatedAt));
        }

        if (filterTimeBetweenByCreatedAt.isPresent()) {
            dataFilters.add(new DataFilter("filter_time_between_by_created_at", "s.created_at",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.BETWEEN,
                    DataFormatTypeFilter.TIME, filterTimeBetweenByCreatedAt));
        }

        if (filterDateTimeBetweenByUpdatedAt.isPresent()) {
            dataFilters.add(new DataFilter("filter_date_time_between_by_updated_at", "s.updated_at",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.BETWEEN,
                    DataFormatTypeFilter.DATETIME, filterDateTimeBetweenByUpdatedAt));
        }

        if (filterDateBetweenByUpdatedAt.isPresent()) {
            dataFilters.add(new DataFilter("filter_date_between_by_updated_at", "s.updated_at",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.BETWEEN,
                    DataFormatTypeFilter.DATE, filterDateBetweenByUpdatedAt));
        }

        if (filterTimeBetweenByUpdatedAt.isPresent()) {
            dataFilters.add(new DataFilter("filter_time_between_by_updated_at", "s.updated_at",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.BETWEEN,
                    DataFormatTypeFilter.TIME, filterTimeBetweenByUpdatedAt));
        }

        if (sortByName.isPresent()) {
            dataFilters.add(new DataFilter("sort_by_name", "s.name", DataTypeFilter.SORT,
                    sortByName));
        }

        if (sortByAddress.isPresent()) {
            dataFilters.add(new DataFilter("sla", "s.address", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, sortByAddress));
        }

        if (sortByPhone.isPresent()) {
            dataFilters.add(new DataFilter("seph", "s.phone", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, sortByPhone));
        }

        if (sortByEmail.isPresent()) {
            dataFilters.add(new DataFilter("slem", "s.email", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, sortByEmail));
        }

        if (sortByWebsite.isPresent()) {
            dataFilters.add(new DataFilter("sewb", "s.website", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, sortByWebsite));
        }

        if (sortByDescription.isPresent()) {
            dataFilters.add(new DataFilter("filter_like_by_description", "s.description",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, sortByDescription));
        }

        if (sortByDescription.isPresent()) {
            dataFilters.add(new DataFilter("sort_by_description", "s.description", DataTypeFilter.SORT,
                    sortByDescription));
        }

        if (sortByCreatedAt.isPresent()) {
            dataFilters.add(new DataFilter("sort_by_created_at", "s.created_at", DataTypeFilter.SORT,
                    sortByCreatedAt));
        }

        if (sortByUpdatedAt.isPresent()) {
            dataFilters.add(new DataFilter("sort_by_updated_at", "s.updated_at", DataTypeFilter.SORT,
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
            List<Map<String, Object>> data = new ArrayList<>();
            Long totalCount = 0L;

            if (filterEqualBySubscriptionTrackingId.isPresent() || activeSession.getIsSuperadmin()) {
                data = this.shopService.getAll(connection, dataFilters, includeFields,
                        excludeFields);
                totalCount = shopService.getCount(connection, dataFilters);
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
    public ResponseEntity<Map<String, Object>> createOne(HttpServletRequest request, HttpServletResponse response,
            @PathVariable Long activeSubscriptionTrackingId,
            @Valid @RequestBody CreateShopDto createDto) throws Exception {

        Session draftSession = request.getAttribute("activeSession") != null
                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                : new Session();

        CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                new TypeReference<CheckPointProjector>() {
                });

        if (!activeSession.getIsSuperadmin()) {
            SubscriptionTrackingProjector activeSubscriptionTracking = activeSession
                    .getIsActiveSubscriptionTracking(activeSubscriptionTrackingId);

            if ((activeSubscriptionTracking.getCurrentShopCount() + 1) > activeSubscriptionTracking
                    .getShopLimit()) {
                throw new HttpException("The shop limit is exceeded", HttpStatus.CONFLICT);
            }
            createDto.setIsActive(true);
            createDto.setSubscriptionTrackingId(activeSubscriptionTrackingId);
        }

        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            Map<String, Object> createdShop = this.shopService.createOne(connection, createDto);

            UpdateSubscriptionTrackingDto updateSubscriptionTrackingDto = new UpdateSubscriptionTrackingDto();
            updateSubscriptionTrackingDto.setCurrentShopCountAction("INCREASE");
            updateSubscriptionTrackingDto.setCurrentShopCount(1);

            this.subscriptionTrackingService.updateOne(connection, activeSubscriptionTrackingId,
                    updateSubscriptionTrackingDto);

            connection.commit();

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setMessage(MessageHelper.CREATED_SUCCESSFULLY)
                    .setData(createdShop)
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
            @RequestBody UpdateShopDto updateDto) throws Exception {

        Session draftSession = request.getAttribute("activeSession") != null
                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                : new Session();

        CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                new TypeReference<CheckPointProjector>() {
                });

        if (!activeSession.getIsSuperadmin()) {
            updateDto.setIsActive(true);
            SubscriptionTrackingProjector activeSubscriptionTracking = activeSession
                    .getIsActiveSubscriptionTracking(activeSubscriptionTrackingId);

            Optional<ShopProjector> activeShopOptional = activeSubscriptionTracking.getShops().stream()
                    .filter(v -> v.getId().equals(id)).findFirst();

            if (!activeShopOptional.isPresent()) {
                throw new HttpException("Shop doesn't exist", HttpStatus.NOT_FOUND);
            }
        }

        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();

            Map<String, Object> updatedShop = shopService.updateOne(connection, id, updateDto);

            connection.commit();

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setMessage(MessageHelper.UPDATED_SUCCESSFULLY)
                    .setData(updatedShop)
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

    @DeleteMapping("/{activeSubscriptionTrackingId}")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> deleteMany(HttpServletRequest request,
            @PathVariable Long activeSubscriptionTrackingId,
            @RequestParam(name = "id", required = true) List<Long> ids) throws Exception {

        Session draftSession = request.getAttribute("activeSession") != null
                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                : new Session();

        CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                new TypeReference<CheckPointProjector>() {
                });

        if (!activeSession.getIsSuperadmin()) {
            activeSession.getIsActiveShops(activeSubscriptionTrackingId, new HashSet<>(ids));
        }

        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            shopService.deleteMany(connection, ids);

            String prefixPath = "shop-logo-images/";
            String resultUploadPath = appProperties.getUploadImagePath() + prefixPath;

            List<DataFilter> dataFilters = new ArrayList<>();
            dataFilters.add(new DataFilter("fei", "s.id", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.ANY,
                    DataFormatTypeFilter.STRING,
                    Optional.of(String.format(" sh.id IN (%s) ",
                            ids.stream()
                                    .map(v -> String.valueOf(v))
                                    .collect(Collectors.joining(", "))))));

            List<Map<String, Object>> baseActiveShops = this.shopService.getAll(connection, dataFilters,
                    Optional.of(List.of()), Optional.of(List.of()));

            if (baseActiveShops.size() == 0) {
                throw new HttpException(MessageHelper.NOT_FOUND, HttpStatus.NOT_FOUND);
            }
            Set<Shop> activeShops = objectMapper.convertValue(baseActiveShops, new TypeReference<Set<Shop>>() {
            });

            /*
             * for (Shop activeShop : activeShops) {
             * String imagePath = activeShop.getLogoImagePath();
             * new File(resultUploadPath + "original_" + imagePath).delete();
             * new File(resultUploadPath + "compressed_" + imagePath).delete();
             * if (imagePath != null) {
             * UpdateShopDto updateShopDto = new UpdateShopDto();
             * updateShopDto.setClearLogoImagePath(true);
             * this.shopService.updateOne(connection, activeShop.getId(), updateShopDto);
             * }
             * }
             */
            UpdateSubscriptionTrackingDto updateSubscriptionTrackingDto = new UpdateSubscriptionTrackingDto();
            updateSubscriptionTrackingDto.setCurrentShopCountAction("DECREASE");
            updateSubscriptionTrackingDto.setCurrentShopCount(activeShops.size());

            this.subscriptionTrackingService.updateOne(connection, activeSubscriptionTrackingId,
                    updateSubscriptionTrackingDto);

            connection.commit();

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
            shopService.deleteManyForever(connection, ids);
            connection.commit();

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
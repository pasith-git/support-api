package com.pinpype.batman.controllers;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
import com.pinpype.batman.dto.CreateMenuDto;
import com.pinpype.batman.dto.UpdateMenuDto;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.helpers.query.SeperatorFilter;
import com.pinpype.batman.models.RoleAccessor;
import com.pinpype.batman.models.Session;
import com.pinpype.batman.models.projectors.CheckPointProjector;
import com.pinpype.batman.services.MenuService;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController()
@RequestMapping("${api-prefix}/menus")
@Validated
public class MenuController {

    @Autowired
    private HikariConnector hikariConnector;

    @Autowired
    private MenuService menuService;

    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request, HttpServletResponse response,
            @RequestParam(name = "filter_equal_by_id", required = false) Optional<String> filterEqualById,
            @RequestParam(name = "filter_global", required = false) Optional<String> filterGlobal,
            @RequestParam(name = "filter_like_by_title", required = false) Optional<String> filterLikeByTitle,
            @RequestParam(name = "filter_like_by_url", required = false) Optional<String> filterLikeByUrl,
            @RequestParam(name = "filter_like_by_icon", required = false) Optional<String> filterLikeByIcon,

            @RequestParam(name = "filter_date_time_between_by_created_at", required = false) Optional<String> filterDateTimeBetweenByCreatedAt,
            @RequestParam(name = "filter_date_between_by_created_at", required = false) Optional<String> filterDateBetweenByCreatedAt,
            @RequestParam(name = "filter_time_between_by_created_at", required = false) Optional<String> filterTimeBetweenByCreatedAt,

            @RequestParam(name = "filter_date_time_between_by_updated_at", required = false) Optional<String> filterDateTimeBetweenByUpdatedAt,
            @RequestParam(name = "filter_date_between_by_updated_at", required = false) Optional<String> filterDateBetweenByUpdatedAt,
            @RequestParam(name = "filter_time_between_by_updated_at", required = false) Optional<String> filterTimeBetweenByUpdatedAt,

            @RequestParam(name = "sort_by_title", required = false) Optional<String> sortByTitle,
            @RequestParam(name = "sort_by_url", required = false) Optional<String> sortByUrl,
            @RequestParam(name = "sort_by_icon", required = false) Optional<String> sortByIcon,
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
            dataFilters.add(new DataFilter("check_is_not_deleted", "m.is_deleted",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.EQUAL,
                    DataFormatTypeFilter.BOOLEAN, Optional.of(false)));
        }

        if (!activeSession.getIsSuperadmin()) {
            if (activeSession.getRoleNames().size() > 0) {
                String roleNamesPunctuation = String.join(", ",
                        activeSession.getRoleNames().stream().map(v -> "?")
                                .collect(Collectors.toList()));
                dataFilters.add(new DataFilter("feros", "feros",
                        DataOperatorTypeFilter.CUSTOM,
                        Optional.of(String.format("(r.name IN (%s) OR r.name IS NULL)", roleNamesPunctuation)),
                        activeSession.getRoleNames()));
                dataFilters.add(new DataFilter("fepros", "fepros",
                        DataOperatorTypeFilter.CUSTOM,
                        Optional.of(String.format("(pr.name IN (%s) OR pr.name IS NULL)", roleNamesPunctuation)),
                        activeSession.getRoleNames()));
            } else {
                dataFilters.add(new DataFilter("ferosis", "r.name",
                        DataTypeFilter.FILTER,
                        DataOperatorTypeFilter.ANY,
                        DataFormatTypeFilter.STRING, SeperatorFilter.AND,
                        Optional.of("r.name IS NULL")));
                dataFilters.add(new DataFilter("fiprnn", "pr.name",
                        DataTypeFilter.FILTER,
                        DataOperatorTypeFilter.ANY,
                        DataFormatTypeFilter.STRING, SeperatorFilter.AND,
                        Optional.of("pr.name IS NULL")));
            }
        }

        if (filterGlobal.isPresent()) {

            dataFilters.add(new DataFilter("g3", "m.title",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
            dataFilters.add(new DataFilter("g4", "m.url",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
            dataFilters.add(new DataFilter("g7", "m.icon",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
            dataFilters.add(new DataFilter("g5", "m.created_at",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));
            dataFilters.add(new DataFilter("g6", "m.updated_at",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, SeperatorFilter.OR, filterGlobal));

        }

        if (filterEqualById.isPresent()) {
            dataFilters.add(new DataFilter("f1", "m.id", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.EQUAL,
                    DataFormatTypeFilter.STRING, filterEqualById));
        }

        if (filterLikeByTitle.isPresent()) {
            dataFilters.add(new DataFilter("f2", "m.title", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, filterLikeByTitle));
        }

        if (filterLikeByUrl.isPresent()) {
            dataFilters.add(new DataFilter("f3", "m.url", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, filterLikeByUrl));
        }

        if (filterLikeByIcon.isPresent()) {
            dataFilters.add(new DataFilter("f10", "m.icon", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, filterLikeByIcon));
        }

        if (filterDateTimeBetweenByCreatedAt.isPresent()) {
            dataFilters.add(new DataFilter("f4", "m.created_at",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.BETWEEN,
                    DataFormatTypeFilter.DATETIME, filterDateTimeBetweenByCreatedAt));
        }

        if (filterDateBetweenByCreatedAt.isPresent()) {
            dataFilters.add(new DataFilter("f5", "m.created_at",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.BETWEEN,
                    DataFormatTypeFilter.DATE, filterDateBetweenByCreatedAt));
        }

        if (filterTimeBetweenByCreatedAt.isPresent()) {
            dataFilters.add(new DataFilter("f6", "m.created_at",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.BETWEEN,
                    DataFormatTypeFilter.TIME, filterTimeBetweenByCreatedAt));
        }

        if (filterDateTimeBetweenByUpdatedAt.isPresent()) {
            dataFilters.add(new DataFilter("f7", "m.updated_at",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.BETWEEN,
                    DataFormatTypeFilter.DATETIME, filterDateTimeBetweenByUpdatedAt));
        }

        if (filterDateBetweenByUpdatedAt.isPresent()) {
            dataFilters.add(new DataFilter("f8", "m.updated_at",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.BETWEEN,
                    DataFormatTypeFilter.DATE, filterDateBetweenByUpdatedAt));
        }

        if (filterTimeBetweenByUpdatedAt.isPresent()) {
            dataFilters.add(new DataFilter("f9", "m.updated_at",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.BETWEEN,
                    DataFormatTypeFilter.TIME, filterTimeBetweenByUpdatedAt));
        }

        if (sortByTitle.isPresent()) {
            dataFilters.add(new DataFilter("s1", "m.title", DataTypeFilter.SORT,
                    sortByTitle));
        }

        if (sortByUrl.isPresent()) {
            dataFilters.add(new DataFilter("s2", "m.url", DataTypeFilter.SORT,
                    sortByUrl));
        }

        if (sortByIcon.isPresent()) {
            dataFilters.add(new DataFilter("s5", "m.icon", DataTypeFilter.SORT,
                    sortByIcon));
        }

        if (sortByCreatedAt.isPresent()) {
            dataFilters.add(new DataFilter("s3", "m.created_at", DataTypeFilter.SORT,
                    sortByCreatedAt));
        }

        if (sortByUpdatedAt.isPresent()) {
            dataFilters.add(new DataFilter("s4", "m.updated_at", DataTypeFilter.SORT,
                    sortByUpdatedAt));
        }

        if (limit.isPresent()) {
            dataFilters.add(new DataFilter("l", "limit", DataTypeFilter.LIMIT,
                    limit));
        }

        if (offset.isPresent()) {
            dataFilters.add(new DataFilter("o", "offset", DataTypeFilter.OFFSET,
                    offset));
        }

        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            List<Map<String, Object>> data = this.menuService.getAll(connection, dataFilters, includeFields,
                    excludeFields);

            Long totalCount = menuService.getCount(connection, dataFilters);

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
    @WithAuthentication(roles = RoleAccessor.SUPERADMIN)
    public ResponseEntity<Map<String, Object>> createOne(HttpServletRequest request, HttpServletResponse response,
            @Valid @RequestBody CreateMenuDto createDto) throws Exception {
        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            Map<String, Object> createdMenu = this.menuService.createOne(connection, createDto);

            connection.commit();

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setMessage(MessageHelper.CREATED_SUCCESSFULLY)
                    .setData(createdMenu)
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
    @WithAuthentication(roles = RoleAccessor.SUPERADMIN)
    public ResponseEntity<Map<String, Object>> updateOne(HttpServletRequest request, @PathVariable Long id,
            @Valid @RequestBody UpdateMenuDto updateDto) throws Exception {

        Session draftSession = request.getAttribute("activeSession") != null
                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                : new Session();

        CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                new TypeReference<CheckPointProjector>() {
                });

        if (!activeSession.getIsSuperadmin()) {
            updateDto.setIsDeleted(false);
        }

        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            Map<String, Object> menu = menuService.updateOne(connection, id, updateDto);

            connection.commit();

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setMessage(MessageHelper.UPDATED_SUCCESSFULLY)
                    .setData(menu)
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
    @WithAuthentication(roles = RoleAccessor.SUPERADMIN)
    public ResponseEntity<Map<String, Object>> deleteMany(HttpServletRequest request,
            @RequestParam(name = "id", required = true) List<Long> ids)
            throws Exception {
        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            menuService.deleteMany(connection, ids);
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
    @WithAuthentication(roles = RoleAccessor.SUPERADMIN)
    public ResponseEntity<Map<String, Object>> deleteManyForever(HttpServletRequest request,
            @RequestParam(name = "id", required = true) List<Long> ids) throws Exception {
        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            menuService.deleteManyForever(connection, ids);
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
package com.bp.billWeb.controllers;

import java.util.ArrayList;
import java.util.Collections;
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

import com.bp.billWeb.builders.ResponseBuilder;
import com.bp.billWeb.dto.CreateMenuDto;
import com.bp.billWeb.dto.UpdateMenuDto;
import com.bp.billWeb.filter.WithAuthentication;
import com.bp.billWeb.helpers.BillRegisterHelper;
import com.bp.billWeb.helpers.MessageHelper;
import com.bp.billWeb.helpers.query.DataFilter;
import com.bp.billWeb.helpers.query.DataFormatTypeFilter;
import com.bp.billWeb.helpers.query.DataOperatorTypeFilter;
import com.bp.billWeb.helpers.query.DataTypeFilter;
import com.bp.billWeb.helpers.query.SeperatorFilter;
import com.bp.billWeb.models.QueryMode;
import com.bp.billWeb.models.RoleAccessor;
import com.bp.billWeb.models.Session;
import com.bp.billWeb.models.projectors.CheckPointProjector;
import com.bp.billWeb.services.MenuService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController()
@RequestMapping("${api-prefix}/menus")
@Validated
public class MenuController {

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
            @RequestParam(name = "filter_like_by_order_number", required = false) Optional<String> filterLikeByOrderNumber,
            @RequestParam(name = "filter_like_by_url", required = false) Optional<String> filterLikeByUrl,
            @RequestParam(name = "filter_like_by_icon", required = false) Optional<String> filterLikeByIcon,
            @RequestParam(name = "filter_equal_by_is_active", required = false) Optional<String> filterLikeByIsActive,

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

        if (activeSession.getRoleNames().size() > 0) {
            String roleNamesPunctuation = String.join(", ",
                    activeSession.getRoleNames().stream().map(v -> "'?'")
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

        if (filterLikeByIsActive.isPresent()) {
            dataFilters.add(new DataFilter("femia", "m.is_active",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.EQUAL,
                    DataFormatTypeFilter.BOOLEAN, filterLikeByIsActive));
            if (filterLikeByIsActive.get().equals("true")) {
                dataFilters.add(new DataFilter("check_active_or_parent_null", "check_active_or_parent_null",
                        DataTypeFilter.FILTER,
                        DataOperatorTypeFilter.ANY,
                        DataFormatTypeFilter.STRING,
                        Optional.of(
                                "(m.parent_id IS NULL OR pm.is_active = TRUE)")));
            }

        }

        if (filterGlobal.isPresent()) {
            List<String> filterGlobalValues = new ArrayList<>(
                    Collections.nCopies(6, BillRegisterHelper
                            .getSqlString("%" + filterGlobal.get() + "%")));
            dataFilters.add(new DataFilter("filter_global", "filter_global",
                    DataOperatorTypeFilter.CUSTOM,
                    Optional.of(
                            "(m.title LIKE ? OR pm.title LIKE ? OR m.url LIKE ? OR m.icon LIKE ? OR m.created_at LIKE ? OR m.updated_at LIKE ?)"),
                    filterGlobalValues));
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

        if (filterLikeByOrderNumber.isPresent()) {
            dataFilters.add(new DataFilter("feorn", "m.order_number", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, filterLikeByOrderNumber));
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

        dataFilters.add(new DataFilter("s4", "m.updated_at", DataTypeFilter.SORT,
                Optional.of("desc")));

        if (limit.isPresent()) {
            dataFilters.add(new DataFilter("l", "limit", DataTypeFilter.LIMIT,
                    limit));
        }

        if (offset.isPresent()) {
            dataFilters.add(new DataFilter("o", "offset", DataTypeFilter.OFFSET,
                    offset));
        }

        try {
            List<Map<String, Object>> data = this.menuService.getAll(dataFilters, includeFields,
                    excludeFields, QueryMode.SPECIFIC);

            Long totalCount = menuService.getCount(dataFilters);

            response.addHeader("X-total-length", totalCount.toString());

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setData(data)
                    .getResponse());

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }

    }

    @PostMapping
    @WithAuthentication(roles = RoleAccessor.SUPERADMIN)
    public ResponseEntity<Map<String, Object>> createOne(HttpServletRequest request, HttpServletResponse response,
            @Valid @RequestBody CreateMenuDto inputDto) throws Exception {
        try {
            Map<String, Object> createdMenu = this.menuService.createOne(inputDto);

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setMessage(MessageHelper.CREATED_SUCCESSFULLY)
                    .setData(createdMenu)
                    .getResponse());

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }
    }

    @PutMapping("/{id}")
    @WithAuthentication(roles = RoleAccessor.SUPERADMIN)
    public ResponseEntity<Map<String, Object>> updateOne(HttpServletRequest request, @PathVariable Long id,
            @Valid @RequestBody UpdateMenuDto inputDto) throws Exception {

        Session draftSession = request.getAttribute("activeSession") != null
                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                : new Session();

        CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                new TypeReference<CheckPointProjector>() {
                });

        try {
            Map<String, Object> menu = menuService.updateOne(id, inputDto);

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setMessage(MessageHelper.UPDATED_SUCCESSFULLY)
                    .setData(menu)
                    .getResponse());

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }

    }

    @DeleteMapping
    @WithAuthentication(roles = RoleAccessor.SUPERADMIN)
    public ResponseEntity<Map<String, Object>> deleteMany(HttpServletRequest request,
            @RequestParam(name = "id", required = true) List<Long> ids)
            throws Exception {
        try {
            menuService.deleteMany(ids);
            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setMessage(MessageHelper.DELETED_SUCCESSFULLY)
                    .getResponse());

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }

    }

    @DeleteMapping("/forever")
    @WithAuthentication(roles = RoleAccessor.SUPERADMIN)
    public ResponseEntity<Map<String, Object>> deleteManyForever(HttpServletRequest request,
            @RequestParam(name = "id", required = true) List<Long> ids) throws Exception {
        try {
            menuService.deleteManyForever(ids);
            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setMessage(MessageHelper.DELETED_SUCCESSFULLY)
                    .getResponse());

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }

    }
}
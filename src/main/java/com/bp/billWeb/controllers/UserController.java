package com.bp.billWeb.controllers;

import java.util.ArrayList;
import java.util.Collections;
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

import com.bp.billWeb.builders.ResponseBuilder;
import com.bp.billWeb.dto.CreateUserDto;
import com.bp.billWeb.dto.UpdateUserDto;
import com.bp.billWeb.filter.WithAuthentication;
import com.bp.billWeb.helpers.BillRegisterHelper;
import com.bp.billWeb.helpers.MessageHelper;
import com.bp.billWeb.helpers.query.DataFilter;
import com.bp.billWeb.helpers.query.DataFormatTypeFilter;
import com.bp.billWeb.helpers.query.DataOperatorTypeFilter;
import com.bp.billWeb.helpers.query.DataTypeFilter;
import com.bp.billWeb.models.QueryMode;
import com.bp.billWeb.models.RoleAccessor;
import com.bp.billWeb.models.Session;
import com.bp.billWeb.models.projectors.CheckPointProjector;
import com.bp.billWeb.services.UserService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController()
@RequestMapping("${api-prefix}/users")
@Validated
public class UserController {

        private static final Logger logger = LogManager.getLogger(UserController.class);

        @Autowired
        private UserService userService;

        @Autowired
        private ObjectMapper objectMapper;

        @GetMapping("/bp-team")
        public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request, HttpServletResponse response)
                        throws Exception {

                List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                dataFilters.add(new DataFilter("filter_by_is_from_bp_team", "u.is_from_bp_team", DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.BOOLEAN, Optional.of(true)));

                List<String> excludeFieldList = new ArrayList<>();

                excludeFieldList.add("user.password");
                excludeFieldList.add("user.roles");
                excludeFieldList.add("user.is_delted");
                excludeFieldList.add("user.is_active");

                try {
                        List<Map<String, Object>> data = new ArrayList<>();
                        Long totalCount = 0L;

                        data = this.userService.getAll(dataFilters, Optional.of(List.of()),
                                        Optional.of(excludeFieldList), QueryMode.SPECIFIC);

                        totalCount = userService.getCount(dataFilters);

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

        @GetMapping
        @WithAuthentication(roles = { RoleAccessor.SUPERADMIN })
        public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request, HttpServletResponse response,
                        @RequestParam(name = "filter_equal_by_id", required = false) Optional<String> filterEqualById,
                        @RequestParam(name = "filter_global", required = false) Optional<String> filterGlobal,
                        @RequestParam(name = "filter_like_by_username", required = false) Optional<String> filterLikeByUsername,
                        @RequestParam(name = "filter_like_by_email", required = false) Optional<String> filterLikeByEmail,
                        @RequestParam(name = "filter_like_by_fullname", required = false) Optional<String> filterLikeByFullname,
                        @RequestParam(name = "filter_like_by_user_level", required = false) Optional<String> filterLikeByUserLevel,
                        @RequestParam(name = "filter_like_by_department_no", required = false) Optional<String> filterLikeByDepartmentNo,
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
                        List<String> filterGlobalValues = new ArrayList<>(
                                        Collections.nCopies(5, BillRegisterHelper
                                                        .getSqlString("%" + filterGlobal.get() + "%")));
                        dataFilters.add(new DataFilter("filter_global", "filter_global",
                                        DataOperatorTypeFilter.CUSTOM,
                                        Optional.of(
                                                        "(u.fullname LIKE ? OR u.email LIKE ? OR u.username LIKE ? OR u.created_at LIKE ? OR u.updated_at LIKE ?)"),
                                        filterGlobalValues));
                }

                if (filterEqualById.isPresent()) {
                        dataFilters.add(new DataFilter("filter_equal_by_id", "u.id", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.NUMBER, filterEqualById));
                }

                if (filterLikeByFullname.isPresent()) {
                        dataFilters.add(new DataFilter("flbfn", "u.fullname", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING,
                                        filterLikeByFullname));
                }

                if (filterLikeByEmail.isPresent()) {
                        dataFilters.add(new DataFilter("filter_like_by_email", "u.email", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING,
                                        filterLikeByEmail));
                }

                if (filterLikeByUserLevel.isPresent()) {
                        dataFilters.add(new DataFilter("flul", "u.user_level", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING,
                                        filterLikeByUserLevel));
                }

                if (filterLikeByDepartmentNo.isPresent()) {
                        dataFilters.add(new DataFilter("fludno", "u.department_no", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING,
                                        filterLikeByDepartmentNo));
                }

                if (filterLikeByUsername.isPresent()) {
                        dataFilters.add(new DataFilter("filter_like_by_username", "u.username",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING,
                                        filterLikeByUsername));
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

                dataFilters.add(new DataFilter("sort_by_updated_at", "u.updated_at", DataTypeFilter.SORT,
                                Optional.of("desc")));

                if (limit.isPresent()) {
                        dataFilters.add(new DataFilter("limit", "limit", DataTypeFilter.LIMIT,
                                        limit));
                }

                if (offset.isPresent()) {
                        dataFilters.add(new DataFilter("offset", "offset", DataTypeFilter.OFFSET,
                                        offset));
                }

                List<String> excludeFieldList = new ArrayList<>();

                excludeFieldList.add("user.password");
                // excludeFieldList.add("user.roles");
                // excludeFieldList.add("user.is_deleted");
                // excludeFieldList.add("user.is_active");

                try {
                        List<Map<String, Object>> data = new ArrayList<>();
                        Long totalCount = 0L;

                        data = this.userService.getAll(dataFilters, includeFields,
                                        excludeFields.map(v -> {
                                                v.addAll(excludeFieldList);
                                                return v;
                                        }).or(() -> Optional.of(excludeFieldList)), QueryMode.SPECIFIC);

                        totalCount = userService.getCount(dataFilters);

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
        public ResponseEntity<Map<String, Object>> createOne(HttpServletRequest request,
                        HttpServletResponse response,
                        @Valid @RequestBody CreateUserDto createDto) throws Exception {

                Session draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                                : new Session();

                CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                                new TypeReference<CheckPointProjector>() {
                                });

                try {

                        Map<String, Object> createdUser = this.userService.createOne(createDto);

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.CREATED_SUCCESSFULLY)
                                        .setData(createdUser)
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
                        @RequestBody UpdateUserDto updateDto) throws Exception {
                try {
                        Map<String, Object> user = userService.updateOne(id, updateDto);

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.UPDATED_SUCCESSFULLY)
                                        .setData(user)
                                        .getResponse());

                } catch (Exception e) {
                        e.printStackTrace();
                        throw e;
                } finally {
                        ;
                }

        }

        @DeleteMapping
        @WithAuthentication(roles = { RoleAccessor.SUPERADMIN })
        public ResponseEntity<Map<String, Object>> deleteMany(HttpServletRequest request,
                        @RequestParam(name = "id", required = true) List<Long> ids)
                        throws Exception {
                try {
                        userService.deleteMany(ids);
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
        @WithAuthentication(roles = { RoleAccessor.SUPERADMIN })
        public ResponseEntity<Map<String, Object>> deleteManyForever(HttpServletRequest request,
                        @RequestParam(name = "id", required = true) List<Long> ids) throws Exception {
                try {
                        userService.deleteManyForever(ids);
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
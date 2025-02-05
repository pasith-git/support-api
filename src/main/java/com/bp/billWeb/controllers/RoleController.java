package com.bp.billWeb.controllers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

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
import com.bp.billWeb.dto.CreateRoleDto;
import com.bp.billWeb.dto.UpdateRoleDto;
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
import com.bp.billWeb.services.RoleService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController()
@RequestMapping("${api-prefix}/roles")
@Validated
public class RoleController {

        @Autowired
        private RoleService roleService;

        @GetMapping
        @WithAuthentication(roles = RoleAccessor.SUPERADMIN)
        public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request, HttpServletResponse response,
                        @RequestParam(name = "filter_global", required = false) Optional<String> filterGlobal,
                        @RequestParam(name = "filter_like_by_name", required = false) Optional<String> filterLikeByName,
                        @RequestParam(name = "filter_like_by_description", required = false) Optional<String> filterLikeByDescription,
                        @RequestParam(name = "filter_date_time_between_by_created_at", required = false) Optional<String> filterDateTimeBetweenByCreatedAt,
                        @RequestParam(name = "filter_date_between_by_created_at", required = false) Optional<String> filterDateBetweenByCreatedAt,
                        @RequestParam(name = "filter_time_between_by_created_at", required = false) Optional<String> filterTimeBetweenByCreatedAt,
                        @RequestParam(name = "filter_date_time_between_by_updated_at", required = false) Optional<String> filterDateTimeBetweenByUpdatedAt,
                        @RequestParam(name = "filter_date_between_by_updated_at", required = false) Optional<String> filterDateBetweenByUpdatedAt,
                        @RequestParam(name = "filter_time_between_by_updated_at", required = false) Optional<String> filterTimeBetweenByUpdatedAt,
                        @RequestParam(name = "sort_by_name", required = false) Optional<String> sortByName,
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
                        List<String> filterGlobalValues = new ArrayList<>(
                                        Collections.nCopies(4, BillRegisterHelper
                                                        .getSqlString("%" + filterGlobal.get() + "%")));
                        dataFilters.add(new DataFilter("filter_global", "filter_global",
                                        DataOperatorTypeFilter.CUSTOM,
                                        Optional.of(
                                                        "(r.name LIKE ? OR r.description LIKE ? OR r.created_at LIKE ? OR r.updated_at LIKE ?)"),
                                        filterGlobalValues));
                }

                if (filterLikeByName.isPresent()) {
                        dataFilters.add(new DataFilter("filter_like_by_name", "r.name", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, filterLikeByName));
                }

                if (filterLikeByDescription.isPresent()) {
                        dataFilters.add(new DataFilter("filter_like_by_description", "r.description",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING, filterLikeByDescription));
                }

                if (filterDateTimeBetweenByCreatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_date_time_between_by_created_at", "r.created_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.DATETIME, filterDateTimeBetweenByCreatedAt));
                }

                if (filterDateBetweenByCreatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_date_between_by_created_at", "r.created_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.DATE, filterDateBetweenByCreatedAt));
                }

                if (filterTimeBetweenByCreatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_time_between_by_created_at", "r.created_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.TIME, filterTimeBetweenByCreatedAt));
                }

                if (filterDateTimeBetweenByUpdatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_date_time_between_by_updated_at", "r.updated_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.DATETIME, filterDateTimeBetweenByUpdatedAt));
                }

                if (filterDateBetweenByUpdatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_date_between_by_updated_at", "r.updated_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.DATE, filterDateBetweenByUpdatedAt));
                }

                if (filterTimeBetweenByUpdatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("filter_time_between_by_updated_at", "r.updated_at",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.BETWEEN,
                                        DataFormatTypeFilter.TIME, filterTimeBetweenByUpdatedAt));
                }

                if (sortByName.isPresent()) {
                        dataFilters.add(new DataFilter("sort_by_name", "r.name", DataTypeFilter.SORT,
                                        sortByName));
                }

                if (sortByDescription.isPresent()) {
                        dataFilters.add(new DataFilter("sort_by_description", "r.description", DataTypeFilter.SORT,
                                        sortByDescription));
                }

                if (sortByCreatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("sort_by_created_at", "r.created_at", DataTypeFilter.SORT,
                                        sortByCreatedAt));
                }

                if (sortByUpdatedAt.isPresent()) {
                        dataFilters.add(new DataFilter("sort_by_updated_at", "r.updated_at", DataTypeFilter.SORT,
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

                List<String> excludeFieldList = new ArrayList<>();

                excludeFieldList.add("role.is_deleted");

                try {
                        List<Map<String, Object>> data = this.roleService.getAll(dataFilters, includeFields,
                                        excludeFields.map(v -> {
                                                v.addAll(excludeFieldList);
                                                return v;
                                        }).or(() -> Optional.of(excludeFieldList)), QueryMode.SPECIFIC);

                        Long totalCount = roleService.getCount(dataFilters);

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
                        @Valid @RequestBody CreateRoleDto createDto) throws Exception {
                try {
                        Map<String, Object> createdRole = this.roleService.createOne(createDto);

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.CREATED_SUCCESSFULLY)
                                        .setData(createdRole)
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
                        @Valid @RequestBody UpdateRoleDto updateDto) throws Exception {
                try {

                        Map<String, Object> updatedRole = roleService.updateOne(id, updateDto);

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.UPDATED_SUCCESSFULLY)
                                        .setData(updatedRole)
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
                        @RequestParam(name = "id", required = true) Set<Long> ids) throws Exception {
                try {
                        roleService.deleteMany(ids);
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
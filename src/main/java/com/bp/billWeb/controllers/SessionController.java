package com.bp.billWeb.controllers;

import java.util.ArrayList;
import java.util.Collections;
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

import com.bp.billWeb.builders.ResponseBuilder;
import com.bp.billWeb.dto.CreateSessionDto;
import com.bp.billWeb.dto.UpdateSessionDto;
import com.bp.billWeb.exceptions.HttpException;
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
import com.bp.billWeb.models.projectors.SessionProjector;
import com.bp.billWeb.services.SessionService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController()
@RequestMapping("${api-prefix}/sessions")
@Validated
public class SessionController {

        @Autowired
        private SessionService sessionService;

        @Autowired
        private ObjectMapper objectMapper;

        @GetMapping
        @WithAuthentication(roles = RoleAccessor.SUPERADMIN)
        public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request, HttpServletResponse response,
                        @RequestParam(name = "filter_global", required = false) Optional<String> filterGlobal,
                        @RequestParam(name = "filter_like_by_ip_address", required = false) Optional<String> filterLikeByIpAddress,
                        @RequestParam(name = "filter_like_by_user_agent", required = false) Optional<String> filterLikeByUserAgent,
                        @RequestParam(name = "filter_date_time_between_by_created_at", required = false) Optional<String> filterDateTimeBetweenByCreatedAt,
                        @RequestParam(name = "filter_date_between_by_created_at", required = false) Optional<String> filterDateBetweenByCreatedAt,
                        @RequestParam(name = "filter_time_between_by_created_at", required = false) Optional<String> filterTimeBetweenByCreatedAt,
                        @RequestParam(name = "filter_date_time_between_by_updated_at", required = false) Optional<String> filterDateTimeBetweenByUpdatedAt,
                        @RequestParam(name = "filter_date_between_by_updated_at", required = false) Optional<String> filterDateBetweenByUpdatedAt,
                        @RequestParam(name = "filter_time_between_by_updated_at", required = false) Optional<String> filterTimeBetweenByUpdatedAt,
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
                                                        "(s.ip_address LIKE ? OR u.username LIKE ? OR s.user_agent LIKE ? OR s.created_at LIKE ? OR s.updated_at LIKE ?)"),
                                        filterGlobalValues));
                }

                if (filterLikeByIpAddress.isPresent()) {
                        dataFilters.add(new DataFilter("flbfn", "s.ip_address", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING,
                                        filterLikeByIpAddress));
                }

                if (filterLikeByUserAgent.isPresent()) {
                        dataFilters.add(new DataFilter("flbua", "s.user_agent", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.LIKE,
                                        DataFormatTypeFilter.STRING,
                                        filterLikeByUserAgent));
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

                dataFilters.add(new DataFilter("sua", "s.updated_at", DataTypeFilter.SORT,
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

                excludeFieldList.add("session.is_deleted");
                excludeFieldList.add("session.user.is_deleted");
                excludeFieldList.add("session.user.is_active");
                excludeFieldList.add("session.user.password");
                excludeFieldList.add("session.user.roles.is_deleted");

                try {
                        List<Map<String, Object>> baseData = this.sessionService.getAll(dataFilters,
                                        includeFields, excludeFields.map(v -> {
                                                v.addAll(excludeFieldList);
                                                return v;
                                        }).or(() -> Optional.of(excludeFieldList)), QueryMode.SPECIFIC);

                        List<SessionProjector> data = this.objectMapper.convertValue(baseData,
                                        new TypeReference<List<SessionProjector>>() {

                                        });

                        Long totalCount = sessionService.getCount(dataFilters);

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
                        @Valid @RequestBody CreateSessionDto createDto) throws Exception {
                try {
                        Map<String, Object> createdSession = this.sessionService.createOne(createDto);

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.CREATED_SUCCESSFULLY)
                                        .setData(createdSession)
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
                        @RequestBody UpdateSessionDto updateSessionDto) throws Exception {
                try {
                        Map<String, Object> data = sessionService.updateOne(id, updateSessionDto);

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.UPDATED_SUCCESSFULLY)
                                        .setData(data)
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
                        @RequestParam(name = "id", required = true) List<Long> ids) throws Exception {

                Session draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                                : new Session();

                CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                                new TypeReference<CheckPointProjector>() {
                                });

                if (ids.stream().anyMatch(v -> activeSession.getId().equals(v))) {
                        throw new HttpException("Can't remove your own session!", HttpStatus.FORBIDDEN);
                }

                try {
                        sessionService.deleteMany(ids);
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

                Session draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                                : new Session();

                CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                                new TypeReference<CheckPointProjector>() {
                                });

                if (ids.stream().anyMatch(v -> activeSession.getId().equals(v))) {
                        throw new HttpException("Can't remove your own session!", HttpStatus.FORBIDDEN);
                }

                try {

                        sessionService.deleteManyForever(ids);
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
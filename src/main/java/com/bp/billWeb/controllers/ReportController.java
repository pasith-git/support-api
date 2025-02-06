package com.bp.billWeb.controllers;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bp.billWeb.builders.ResponseBuilder;
import com.bp.billWeb.filter.WithAuthentication;
import com.bp.billWeb.helpers.query.DataFilter;
import com.bp.billWeb.helpers.query.DataFormatTypeFilter;
import com.bp.billWeb.helpers.query.DataOperatorTypeFilter;
import com.bp.billWeb.helpers.query.DataTypeFilter;
import com.bp.billWeb.helpers.query.SeperatorFilter;
import com.bp.billWeb.models.Session;
import com.bp.billWeb.models.projectors.CheckPointProjector;
import com.bp.billWeb.services.MenuService;
import com.bp.billWeb.services.UserService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController()
@RequestMapping("${api-prefix}/reports")
@Validated
public class ReportController {

        @Autowired
        private UserService userService;

        @Autowired
        private MenuService menuService;

        @Autowired
        private ObjectMapper objectMapper;

        @GetMapping
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request, HttpServletResponse response)
                        throws Exception {

                List<DataFilter> userFilters = new ArrayList<DataFilter>();
                List<DataFilter> menuFilters = new ArrayList<DataFilter>();

                Session draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                                : new Session();

                CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                                new TypeReference<CheckPointProjector>() {
                                });

                try {
                        Map<String, Object> data = new LinkedHashMap<>();

                        Long totalUserCount = 0L;
                        Long totalMenuCount = 0L;

                        {
                                userFilters.add(new DataFilter("check_is_not_deleted", "u.is_deleted",
                                                DataTypeFilter.FILTER,
                                                DataOperatorTypeFilter.EQUAL,
                                                DataFormatTypeFilter.BOOLEAN, Optional.of(false)));

                                userFilters.add(new DataFilter("check_is_active", "u.is_active",
                                                DataTypeFilter.FILTER,
                                                DataOperatorTypeFilter.EQUAL,
                                                DataFormatTypeFilter.BOOLEAN, Optional.of(true)));
                        }

                        {

                                if (activeSession.getRoleNames().size() > 0) {
                                        String roleNamesPunctuation = String.join(", ",
                                                        activeSession.getRoleNames().stream().map(v -> "'?'")
                                                                        .collect(Collectors.toList()));
                                        menuFilters.add(new DataFilter("feros", "feros",
                                                        DataOperatorTypeFilter.CUSTOM,
                                                        Optional.of(String.format("(r.name IN (%s) OR r.name IS NULL)",
                                                                        roleNamesPunctuation)),
                                                        activeSession.getRoleNames()));
                                        menuFilters.add(new DataFilter("fepros", "fepros",
                                                        DataOperatorTypeFilter.CUSTOM,
                                                        Optional.of(String.format(
                                                                        "(pr.name IN (%s) OR pr.name IS NULL)",
                                                                        roleNamesPunctuation)),
                                                        activeSession.getRoleNames()));
                                } else {
                                        menuFilters.add(new DataFilter("ferosis", "r.name",
                                                        DataTypeFilter.FILTER,
                                                        DataOperatorTypeFilter.ANY,
                                                        DataFormatTypeFilter.STRING, SeperatorFilter.AND,
                                                        Optional.of("r.name IS NULL")));
                                        menuFilters.add(new DataFilter("fiprnn", "pr.name",
                                                        DataTypeFilter.FILTER,
                                                        DataOperatorTypeFilter.ANY,
                                                        DataFormatTypeFilter.STRING, SeperatorFilter.AND,
                                                        Optional.of("pr.name IS NULL")));
                                }

                                menuFilters.add(new DataFilter("femia", "m.is_active",
                                                DataTypeFilter.FILTER,
                                                DataOperatorTypeFilter.EQUAL,
                                                DataFormatTypeFilter.BOOLEAN, Optional.of(true)));
                                menuFilters.add(new DataFilter("check_active_or_parent_null",
                                                "check_active_or_parent_null",
                                                DataTypeFilter.FILTER,
                                                DataOperatorTypeFilter.ANY,
                                                DataFormatTypeFilter.STRING,
                                                Optional.of(
                                                                "(m.url IS NOT NULL AND pm.is_active = TRUE) OR (m.url IS NOT NULL AND m.parent_id IS NULL)")));

                                menuFilters.add(new DataFilter("check_is_not_deleted", "m.is_deleted",
                                                DataTypeFilter.FILTER,
                                                DataOperatorTypeFilter.EQUAL,
                                                DataFormatTypeFilter.BOOLEAN, Optional.of(false)));

                        }

                        totalUserCount = userService.getCount(userFilters);
                        totalMenuCount = menuService.getCount(menuFilters);

                        data.put("user_total", totalUserCount);
                        data.put("menu_total", totalMenuCount);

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

}
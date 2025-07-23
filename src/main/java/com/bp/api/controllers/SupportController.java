package com.bp.api.controllers;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bp.api.builders.ResponseBuilder;
import com.bp.api.connectors.HikariConnector;
import com.bp.api.dto.InquiryDto;
import com.bp.api.dto.PaymentDetailsDto;
import com.bp.api.dto.PaymentDto;
import com.bp.api.dto.PaymentStatusDto;
import com.bp.api.dto.ReverseDto;
import com.bp.api.exceptions.HttpException;
import com.bp.api.filter.WithAuthentication;
import com.bp.api.handlers.GlobalExceptionHandler;
import com.bp.api.helpers.ReflectionHelper;
import com.bp.api.helpers.UserAgentHelper;
import com.bp.api.helpers.query.DataFilter;
import com.bp.api.helpers.query.DataFormatTypeFilter;
import com.bp.api.helpers.query.DataOperatorTypeFilter;
import com.bp.api.helpers.query.DataTypeFilter;
import com.bp.api.helpers.query.SeperatorFilter;
import com.bp.api.models.JwtPayload;
import com.bp.api.models.PaymentDetail;
import com.bp.api.models.Provider;
import com.bp.api.models.QueryMode;
import com.bp.api.models.RoleAccessor;
import com.bp.api.models.projectors.CheckPointProjector;
import com.bp.api.services.AuthService;
import com.bp.api.services.ExternalService;
import com.bp.api.services.InternalService;
import com.bp.api.services.SupportService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("${api-prefix}/support")
@Validated
public class SupportController {
    @Autowired
    private HikariConnector hikariConnector;

    @Autowired
    private SupportService supportService;

    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping("/tb_ws_txn_log")
    public ResponseEntity<Map<String, Object>> getAllTbWsTxnLogs(HttpServletRequest request,
            HttpServletResponse response,
            @RequestParam(name = "offset", required = false) Optional<String> offset,
            @RequestParam(name = "limit", required = false) Optional<String> limit,

            @RequestParam(name = "include_fields", required = false) Optional<List<String>> includeFields,
            @RequestParam(name = "exclude_fields", required = false) Optional<List<String>> excludeFields)
            throws Exception {

        List<DataFilter> dataFilters = new ArrayList<DataFilter>();

        dataFilters.add(new DataFilter("filter_l_xref", "l.xref", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.EQUAL,
                DataFormatTypeFilter.STRING,
                Optional.of("BCM2LVI2507181656385R3")));

        if (limit.isPresent()) {
            dataFilters.add(new DataFilter("l", "limit", DataTypeFilter.LIMIT,
                    limit));
        }

        if (offset.isPresent()) {
            dataFilters.add(new DataFilter("o", "offset", DataTypeFilter.OFFSET,
                    offset));
        }

        HikariDataSource dataSource = hikariConnector.connectUatBpdr();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            List<Object> data = this.supportService.getAllTbWsTxnLogs(connection, dataFilters,
                    includeFields,
                    excludeFields, QueryMode.SPECIFIC);

            Long totalCount = supportService.getCount(connection, dataFilters);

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

}
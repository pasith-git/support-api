package com.bp.api.controllers;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bp.api.builders.ResponseBuilder;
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
import com.bp.api.models.JwtPayload;
import com.bp.api.models.PaymentDetail;
import com.bp.api.models.Provider;
import com.bp.api.models.QueryMode;
import com.bp.api.services.AuthService;
import com.bp.api.services.ExternalService;
import com.bp.api.services.InternalService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@RestController
@RequestMapping("${api-prefix}/edl")
@Validated
public class EdlController {

        private final String SERVICE_CODE = "ELECTRICT";

        @Autowired
        private InternalService internalService;

        @Autowired
        private ReflectionHelper reflectionHelper;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private ExternalService externalService;

        @Autowired
        private UserAgentHelper userAgentHelper;

        @Autowired
        private AuthService authService;

        private static final Logger logger = LogManager.getLogger(GlobalExceptionHandler.class);

        @PostMapping("/payment-details")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> paymentDetails(HttpServletRequest request,
                        HttpServletResponse response,
                        @Valid @RequestBody PaymentDetailsDto inputDto) throws Exception {

                logger.info("================== PAYMENT DETAILS ==================");

                JwtPayload draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((JwtPayload) request.getAttribute("activeSession")).get()
                                : new JwtPayload();

                try {

                        Map<String, Object> inputData = this.authService.decryptData(draftSession.getApiKey(),
                                        inputDto.getSignature());

                        this.authService.getAllowedIp(draftSession, SERVICE_CODE,
                                        this.userAgentHelper.getClientIp(request));

                        Map<String, Object> baseInputData = new LinkedHashMap<>();
                        for (Map.Entry<String, Object> entry : reflectionHelper.toMap(inputDto).entrySet()) {
                                if (entry.getKey() != "signature") {
                                        baseInputData.put(entry.getKey(), entry.getValue());
                                }
                        }

                        if (!inputData.equals(baseInputData)) {
                                throw new HttpException(
                                                Map.of("responseCode", "92", "responseDesc", "Invalid signature"),
                                                HttpStatus.BAD_REQUEST);
                        }

                        List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                        dataFilters.add(new DataFilter("filter_service_code", "service_code", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.STRING,
                                        Optional.of(SERVICE_CODE)));

                        dataFilters.add(new DataFilter("filter_date", "filter_date",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.ANY,
                                        DataFormatTypeFilter.STRING,
                                        Optional.of(String.format(
                                                        " TRUNC(twtl.date_log) BETWEEN TO_DATE('%s', 'DD/MM/YYYY') AND TO_DATE('%s', 'DD/MM/YYYY')",
                                                        inputDto.getFromDate(), inputDto.getToDate()))));

                        List<Map<String, Object>> baseData = this.internalService.getTbWsTxnLogs(dataFilters,
                                        Optional.of(List.of()),
                                        Optional.of(List.of()), QueryMode.ALL);

                        List<PaymentDetail> result = this.objectMapper.convertValue(baseData,
                                        new TypeReference<List<PaymentDetail>>() {

                                        });

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setData(result)
                                        .getResponse());
                } catch (

                Exception e) {
                        throw e;
                } finally {
                        ;
                }
        }

        @PostMapping("/payment-status")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> paymentStatus(HttpServletRequest request,
                        HttpServletResponse response,
                        @Valid @RequestBody PaymentStatusDto inputDto) throws Exception {

                logger.info("================== PAYMENT STATUS ==================");

                JwtPayload draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((JwtPayload) request.getAttribute("activeSession")).get()
                                : new JwtPayload();

                try {

                        Map<String, Object> inputData = this.authService.decryptData(draftSession.getApiKey(),
                                        inputDto.getSignature());

                        this.authService.getAllowedIp(draftSession, SERVICE_CODE,
                                        this.userAgentHelper.getClientIp(request));

                        Map<String, Object> baseInputData = new LinkedHashMap<>();
                        for (Map.Entry<String, Object> entry : reflectionHelper.toMap(inputDto).entrySet()) {
                                if (entry.getKey() != "signature") {
                                        baseInputData.put(entry.getKey(), entry.getValue());
                                }
                        }

                        if (!inputData.equals(baseInputData)) {
                                throw new HttpException(
                                                Map.of("responseCode", "92", "responseDesc", "Invalid signature"),
                                                HttpStatus.BAD_REQUEST);
                        }

                        List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                        dataFilters.add(new DataFilter("filter_xref", "twtl.xref",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.STRING,
                                        Optional.of(inputDto.getXref())));

                        dataFilters.add(new DataFilter("filter_service_code", "service_code", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.STRING,
                                        Optional.of(SERVICE_CODE)));

                        List<Map<String, Object>> baseData = this.internalService.getTbWsTxnLogs(dataFilters,
                                        Optional.of(List.of()),
                                        Optional.of(List.of()), QueryMode.ALL);

                        List<PaymentDetail> result = this.objectMapper.convertValue(baseData,
                                        new TypeReference<List<PaymentDetail>>() {

                                        });

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setData(result)
                                        .getResponse());
                } catch (

                Exception e) {
                        throw e;
                } finally {
                        ;
                }
        }

        @PostMapping("/inquiry")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> inquiry(HttpServletRequest request,
                        HttpServletResponse response,
                        @Valid @RequestBody InquiryDto inputDto) throws Exception {

                logger.info("================== INQUIRY ==================");

                JwtPayload draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((JwtPayload) request.getAttribute("activeSession")).get()
                                : new JwtPayload();

                try {

                        Map<String, Object> inputData = this.authService.decryptData(draftSession.getApiKey(),
                                        inputDto.getSignature());

                        this.authService.getAllowedIp(draftSession, SERVICE_CODE,
                                        this.userAgentHelper.getClientIp(request));
                        this.authService.getAllowedPay(draftSession, SERVICE_CODE, inputDto.getProviderCode());

                        Map<String, Object> baseInputData = new LinkedHashMap<>();
                        for (Map.Entry<String, Object> entry : reflectionHelper.toMap(inputDto).entrySet()) {
                                if (entry.getKey() != "signature") {
                                        baseInputData.put(entry.getKey(), entry.getValue());
                                }
                        }

                        if (!inputData.equals(baseInputData)) {
                                throw new HttpException(
                                                Map.of("responseCode", "92", "responseDesc", "Invalid signature"),
                                                HttpStatus.BAD_REQUEST);
                        }

                        Map<String, Object> result = this.externalService.inquiry(draftSession.getUsername(),
                                        SERVICE_CODE, inputDto);

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setData(result)
                                        .setStatus(HttpStatus.OK)
                                        .getResponse());
                } catch (

                Exception e) {
                        throw e;
                } finally {
                        ;
                }
        }

        @PostMapping("/pay")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> pay(HttpServletRequest request,
                        HttpServletResponse response, @Valid @RequestBody PaymentDto inputDto) throws Exception {

                logger.info("================== PAYMENT ==================");

                JwtPayload draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((JwtPayload) request.getAttribute("activeSession")).get()
                                : new JwtPayload();

                try {

                        Map<String, Object> inputData = this.authService.decryptData(draftSession.getApiKey(),
                                        inputDto.getSignature());

                        this.authService.getAllowedIp(draftSession, SERVICE_CODE,
                                        this.userAgentHelper.getClientIp(request));
                        this.authService.getAllowedPay(draftSession, SERVICE_CODE, inputDto.getProviderCode());

                        Map<String, Object> baseInputData = new LinkedHashMap<>();
                        for (Map.Entry<String, Object> entry : reflectionHelper.toMap(inputDto).entrySet()) {
                                if (entry.getKey() != "signature" && !entry.getKey().contains("ignore")) {
                                        baseInputData.put(entry.getKey(), entry.getValue());
                                }
                        }

                        inputData.put("amount", new BigDecimal(inputData.get("amount").toString()));

                        if (!inputData.equals(baseInputData)) {
                                throw new HttpException(
                                                Map.of("responseCode", "92", "responseDesc", "Invalid signature"),
                                                HttpStatus.BAD_REQUEST);
                        }

                        List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                        dataFilters.add(new DataFilter("fcid", "p.cod_inst_id", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.STRING,
                                        Optional.of("titanic")));

                        dataFilters.add(new DataFilter("fid", "p.is_disabled", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.STRING,
                                        Optional.of("N")));

                        List<Map<String, Object>> baseProviders = this.internalService.getProviders(dataFilters,
                                        Optional.of(List.of()),
                                        Optional.of(List.of()), QueryMode.ALL);

                        if (baseProviders.size() == 0) {
                                throw new HttpException("No providers found", HttpStatus.NOT_FOUND);
                        }

                        Provider providers = this.objectMapper.convertValue(baseProviders.get(0),
                                        new TypeReference<Provider>() {
                                        });

                        inputDto.setAccNo(providers.getAcctNo());
                        inputDto.setAcctCcy(providers.getAcctCcy());
                        inputDto.setAcctType(providers.getAcctType());

                        Map<String, Object> result = this.externalService.pay(draftSession.getUsername(), SERVICE_CODE,
                                        inputDto);

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setData(result)
                                        .setStatus(HttpStatus.OK)
                                        .getResponse());
                } catch (

                Exception e) {
                        throw e;
                } finally {
                        ;
                }
        }

        @PostMapping("/reverse")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> reverse(HttpServletRequest request,
                        HttpServletResponse response,
                        @Valid @RequestBody ReverseDto inputDto) throws Exception {

                logger.info("================== REVERSE ==================");

                JwtPayload draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((JwtPayload) request.getAttribute("activeSession")).get()
                                : new JwtPayload();

                try {

                        Map<String, Object> inputData = this.authService.decryptData(draftSession.getApiKey(),
                                        inputDto.getSignature());

                        this.authService.getAllowedIp(draftSession, SERVICE_CODE,
                                        this.userAgentHelper.getClientIp(request));
                        this.authService.getAllowedPay(draftSession, SERVICE_CODE, inputDto.getProviderCode());

                        Map<String, Object> baseInputData = new LinkedHashMap<>();
                        for (Map.Entry<String, Object> entry : reflectionHelper.toMap(inputDto).entrySet()) {
                                if (entry.getKey() != "signature" && !entry.getKey().contains("ignore")) {
                                        baseInputData.put(entry.getKey(), entry.getValue());
                                }
                        }

                        if (!inputData.equals(baseInputData)) {
                                throw new HttpException(
                                                Map.of("responseCode", "92", "responseDesc", "Invalid signature"),
                                                HttpStatus.BAD_REQUEST);
                        }

                        List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                        dataFilters.add(new DataFilter("fsc", "service_code", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.STRING,
                                        Optional.of(SERVICE_CODE)));

                        dataFilters.add(new DataFilter("fir", "is_reverse", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.STRING,
                                        Optional.of("N")));

                        dataFilters.add(new DataFilter("fsbn", "statement_bill_no", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.STRING,
                                        Optional.of(inputDto.getStatementBillNo())));

                        List<Map<String, Object>> basePayments = this.internalService.getTbWsTxnLogs(dataFilters,
                                        Optional.of(List.of()),
                                        Optional.of(List.of()), QueryMode.ALL);

                        if (basePayments.size() == 0) {
                                throw new HttpException("statement bill no not found", HttpStatus.NOT_FOUND);
                        }

                        PaymentDetail activePayment = this.objectMapper.convertValue(basePayments.get(0),
                                        new TypeReference<PaymentDetail>() {

                                        });

                        inputDto.setOriginalXref(activePayment.getXref());
                        inputDto.setAmount(new BigDecimal(activePayment.getOffsetAmt().toString()));

                        Map<String, Object> result = this.externalService.reverse(draftSession.getUsername(),
                                        SERVICE_CODE, inputDto);

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setData(result)
                                        .setStatus(HttpStatus.OK)
                                        .getResponse());
                } catch (

                Exception e) {
                        throw e;
                } finally {
                        ;
                }
        }
}

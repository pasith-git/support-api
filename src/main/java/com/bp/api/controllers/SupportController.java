package com.bp.api.controllers;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bp.api.builders.QueryStringBuilder2;
import com.bp.api.builders.ResponseBuilder;
import com.bp.api.connectors.HikariConnector;
import com.bp.api.exceptions.HttpException;
import com.bp.api.helpers.LaoCoverteringHelper;
import com.bp.api.helpers.ModelField;
import com.bp.api.helpers.RsaHelper;
import com.bp.api.helpers.query.DataFilter;
import com.bp.api.helpers.query.DataFormatTypeFilter;
import com.bp.api.helpers.query.DataOperatorTypeFilter;
import com.bp.api.helpers.query.DataTypeFilter;
import com.bp.api.models.MappingNode;
import com.bp.api.models.PingResult;
import com.bp.api.models.QueryMode;
import com.bp.api.services.BpService;
import com.bp.api.services.PingService;
import com.bp.api.services.SupportService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("${api-prefix}/support")
@Validated
public class SupportController {
    @Autowired
    private HikariConnector hikariConnector;

    @Autowired
    private SupportService supportService;

    @Autowired
    private LaoCoverteringHelper laoCoverteringHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PingService pingService;

    @Autowired
    private QueryStringBuilder2 queryStringBuilder2;

    @Autowired
    private RsaHelper rsaHelper;

    @Autowired
    private BpService bpService;

    @GetMapping("/daily")
    public ResponseEntity<Map<String, Object>> daily(HttpServletRequest request) throws Exception {

        List<PingResult> electrictServers = new ArrayList<>();

        electrictServers.add(new PingResult("EDL_ATTAPUE", "192.168.58.3"));
        electrictServers.add(new PingResult("EDL_BOKEO", "192.168.47.3"));
        electrictServers.add(new PingResult("EDL_BOLIKHAMXAY", "192.168.52.3"));
        electrictServers.add(new PingResult("EDL_CHAMPASAK", "192.168.55.3"));
        electrictServers.add(new PingResult("EDL_HUAPHANH", "192.168.44.3"));
        electrictServers.add(new PingResult("EDL_KHAMMUANE", "192.168.53.3"));
        electrictServers.add(new PingResult("EDL_LUANGNAMTHA", "192.168.43.3"));
        electrictServers.add(new PingResult("EDL_LUANGPRABANG", "192.168.32.3"));
        electrictServers.add(new PingResult("EDL_OUDOMXAY", "192.168.46.3"));
        electrictServers.add(new PingResult("EDL_PHONGSALY", "192.168.42.3"));
        electrictServers.add(new PingResult("EDL_SALAVAN", "192.168.52.3"));
        electrictServers.add(new PingResult("EDL_SAVANNAKETH", "192.168.54.3"));
        electrictServers.add(new PingResult("EDL_SEKONG", "192.168.57.3"));
        electrictServers.add(new PingResult("EDL_VIENTIANE", "192.168.51.3"));
        electrictServers.add(new PingResult("EDL_XAYSOMBOUN", "192.168.48.3"));
        electrictServers.add(new PingResult("EDL_XAYYABOULY", "192.168.50.3"));
        electrictServers.add(new PingResult("EDL_XIENGKHUANG", "192.168.45.3"));

        List<String> electrictProviders = List.of("EDL_ATTAPUE", "EDL_BOKEO", "EDL_BOLIKHAMXAY", "EDL_CHAMPASAK",
                "EDL_HUAPHANH", "EDL_KHAMMUANE", "EDL_LUANGNAMTHA", "EDL_LAUNGPRABANG", "EDL_OUDOMXAY", "EDL_PHONGSALY",
                "EDL_SALAVAN", "EDL_SAVANNAKETH", "EDL_SEKONG", "EDL_VIENTIANE", "EDL_XAYSOMBOUN", "EDL_XAYYABOULY",
                "EDL_XIENGKHUANG");

        List<Map<String, Long>> electrictBankAccounts = new ArrayList<>();
        List<Map<String, Object>> electrictTableServers = new ArrayList<>();
        List<Map<String, Object>> easyTaxAndLNSWlogs9593 = new ArrayList<>();
        List<Map<String, Object>> easyTaxAndLNSWlogCode = new ArrayList<>();
        List<Map<String, Object>> reverseMofLogs = new ArrayList<>();
        List<Map<String, Object>> timeoutOperationNotSuccessLogs = new ArrayList<>();
        List<Map<String, Object>> wipoFees = new ArrayList<>();
        List<Map<String, Object>> autoDebitLogs = new ArrayList<>();
        List<Map<String, Object>> reverseServiceLogs = new ArrayList<>();
        Long ttllFee = 0L;
        Long tblFeeCharge = 0L;

        {
            HikariDataSource dataSource = hikariConnector.connectBpw();
            try (Connection connection = dataSource.getConnection()) {
                {
                    List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                    dataFilters.add(new DataFilter("1", "l.service_code", DataTypeFilter.FILTER,
                            DataOperatorTypeFilter.IN,
                            DataFormatTypeFilter.STRING,
                            Optional.of("EASYTAX, LNSW")));

                    dataFilters.add(new DataFilter("2", "l.resp_code", DataTypeFilter.FILTER,
                            DataOperatorTypeFilter.IN,
                            DataFormatTypeFilter.STRING,
                            Optional.of("95, 93")));

                    easyTaxAndLNSWlogs9593 = this.supportService.getTbServiceLogs(connection, dataFilters,
                            Optional.of(Collections.emptyList()), Optional.of(Collections.emptyList()),
                            QueryMode.SPECIFIC);
                }

                {
                    List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                    dataFilters.add(new DataFilter("1", "l.service_code", DataTypeFilter.FILTER,
                            DataOperatorTypeFilter.ANY,
                            DataFormatTypeFilter.STRING,
                            Optional.of(
                                    "RESP_CODE = '06' AND TRUNC(TXN_DATE) = TRUNC(sysdate) AND ACTION = 'PAY' AND RESP_DESC = 'Operation not Success'")));

                    timeoutOperationNotSuccessLogs = this.supportService.getTbServiceLogs(connection, dataFilters,
                            Optional.of(Collections.emptyList()), Optional.of(Collections.emptyList()),
                            QueryMode.SPECIFIC);
                }

                {
                    List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                    dataFilters.add(new DataFilter("s", "s", DataTypeFilter.FILTER,
                            DataOperatorTypeFilter.ANY,
                            DataFormatTypeFilter.STRING,
                            Optional.of(
                                    "(A.TRAN - A.L_TRAN <> 0 OR A.FINLINK_AMT - A.L_FINLINK_AMT <> 0 OR A.TOTAL_AMT - A.L_TOTAL_AMT <> 0) AND A.DATA_DATE > 20250103")));

                    MappingNode mappingNode = new MappingNode("A", null, false, "A_TRAN",
                            List.of(ModelField.finLinkReconcileFields));

                    easyTaxAndLNSWlogCode = this.supportService.getCustomQuery(connection,
                            "BPAY_WEB.TB_FINLINK_RECONCILE A",
                            queryStringBuilder2.generateCustomColumns(ModelField.finLinkReconcileFields, "A") + " , "
                                    + "A.TRAN - A.L_TRAN AS A_DIFF_TRAN, A.FINLINK_AMT - A.L_FINLINK_AMT AS A_DIFF_FINLINK, A.TOTAL_AMT - A.L_TOTAL_AMT AS A_DIF_TOTAL",
                            mappingNode, dataFilters,
                            Optional.of(Collections.emptyList()), Optional.of(Collections.emptyList()),
                            QueryMode.SPECIFIC);
                }

                {
                    List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                    dataFilters.add(new DataFilter("s", "s", DataTypeFilter.FILTER,
                            DataOperatorTypeFilter.ANY,
                            DataFormatTypeFilter.STRING,
                            Optional.of(
                                    "A.SERVICE_CODE = 'LNSW' AND A.ACTION = 'PAY_INVOICE' AND A.RESP_CODE = '19' AND A.RESP_DESC LIKE 'Reverse%'")));

                    MappingNode mappingNode = new MappingNode("A", null, false, "A_XREF",
                            List.of(ModelField.tbServiceLogFields));

                    reverseServiceLogs = this.supportService.getCustomQuery(connection,
                            "BPAY_WEB.TB_SERVICE_LOG A",
                            queryStringBuilder2.generateCustomColumns(ModelField.tbServiceLogFields, "A"),
                            mappingNode, dataFilters,
                            Optional.of(Collections.emptyList()), Optional.of(Collections.emptyList()),
                            QueryMode.SPECIFIC);
                }

                {
                    List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                    dataFilters.add(new DataFilter("s", "s", DataTypeFilter.FILTER,
                            DataOperatorTypeFilter.ANY,
                            DataFormatTypeFilter.STRING,
                            Optional.of(
                                    "RESP_CODE <> '00' AND ACTION = 'REV'")));

                    MappingNode mappingNode = new MappingNode("A", null, false, "A_XREF",
                            List.of(ModelField.finLinkReconcileFields));

                    reverseMofLogs = this.supportService.getCustomQuery(connection,
                            "BPAY_WEB.TB_REVERSE_MOF_LOG A",
                            queryStringBuilder2.generateCustomColumns(ModelField.reverseMofLogFields, "A"),
                            mappingNode, dataFilters,
                            Optional.of(Collections.emptyList()), Optional.of(Collections.emptyList()),
                            QueryMode.SPECIFIC);
                }

                {
                    List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                    dataFilters.add(new DataFilter("s", "s", DataTypeFilter.FILTER,
                            DataOperatorTypeFilter.ANY,
                            DataFormatTypeFilter.STRING,
                            Optional.of(
                                    "A.AUTO_DEBIT_AMOUNT <> A.CORE_AMOUNT")));

                    MappingNode mappingNode = new MappingNode("A", null, false, "A_DATA_DATE",
                            List.of(ModelField.autoDebitFields));

                    autoDebitLogs = this.supportService.getCustomQuery(connection,
                            "BPAY_WEB.TB_MONITOR_AUTO_DEBIT A",
                            queryStringBuilder2.generateCustomColumns(ModelField.autoDebitFields, "A"),
                            mappingNode, dataFilters,
                            Optional.of(Collections.emptyList()), Optional.of(Collections.emptyList()),
                            QueryMode.SPECIFIC);
                }

                {
                    List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                    dataFilters.add(new DataFilter("s", "s", DataTypeFilter.FILTER,
                            DataOperatorTypeFilter.ANY,
                            DataFormatTypeFilter.STRING,
                            Optional.of(
                                    "A.RESP_CODE <> '00'")));

                    MappingNode mappingNode = new MappingNode("A", null, false, "A_XREF",
                            List.of(ModelField.wipoFeeFields));

                    wipoFees = this.supportService.getCustomQuery(connection,
                            "BPAY_WEB.TB_WIPO_ALLOCATE_FEES A",
                            queryStringBuilder2.generateCustomColumns(ModelField.wipoFeeFields, "A"),
                            mappingNode, dataFilters,
                            Optional.of(Collections.emptyList()), Optional.of(Collections.emptyList()),
                            QueryMode.SPECIFIC);
                }

            } catch (Exception e) {
                try (Connection connection = dataSource.getConnection()) {
                    if (connection != null) {
                        connection.rollback();
                    }
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                    throw e;
                }
                e.printStackTrace();
                throw e;
            } finally {
                try (Connection connection = dataSource.getConnection()) {
                    if (connection != null) {
                        connection.close();
                    }
                } catch (SQLException closeEx) {
                    closeEx.printStackTrace();
                }
            }
        }

        {
            HikariDataSource dataSource = hikariConnector.connectProdBpdr();
            try (Connection connection = dataSource.getConnection()) {
                List<DataFilter> dataFilters = new ArrayList<DataFilter>();
                electrictTableServers = this.supportService.getTblEdlServer(connection, dataFilters,
                        Optional.of(Collections.emptyList()), Optional.of(Collections.emptyList()), QueryMode.SPECIFIC);
                electrictProviders.forEach(ep -> {
                    try {
                        electrictBankAccounts.add(Map.of(ep,
                                this.supportService.getCustomCount(connection, String.format("account@%s", ep),
                                        dataFilters)));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            } catch (Exception e) {
                try (Connection connection = dataSource.getConnection()) {
                    if (connection != null) {
                        connection.rollback();
                    }
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                    throw e;
                }
                e.printStackTrace();
                throw e;
            } finally {
                try (Connection connection = dataSource.getConnection()) {
                    if (connection != null) {
                        connection.close();
                    }
                } catch (SQLException closeEx) {
                    closeEx.printStackTrace();
                }
            }
        }

        {
            HikariDataSource dataSource = hikariConnector.connectBpw();
            try (Connection connection = dataSource.getConnection()) {

                {
                    List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                    dataFilters.add(new DataFilter("s", "s", DataTypeFilter.FILTER,
                            DataOperatorTypeFilter.ANY,
                            DataFormatTypeFilter.STRING,
                            Optional.of(
                                    " (res_code <> '00' OR res_code IS NULL) AND EXTRACT(YEAR FROM deduct_date) >= '2025' ")));

                    dataFilters.add(new DataFilter("sort_by_deduct_date", "deduct_date", DataTypeFilter.SORT,
                            Optional.of("DESC")));

                    ttllFee = this.supportService.getCustomCount(connection, "BPAY_WEB.ttll_fee", dataFilters);

                }

            } catch (Exception e) {
                try (Connection connection = dataSource.getConnection()) {
                    if (connection != null) {
                        connection.rollback();
                    }
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                    throw e;
                }
                e.printStackTrace();
                throw e;
            } finally {
                try (Connection connection = dataSource.getConnection()) {
                    if (connection != null) {
                        connection.close();
                    }
                } catch (SQLException closeEx) {
                    closeEx.printStackTrace();
                }
            }
        }

        {
            HikariDataSource dataSource = hikariConnector.connectBpw();
            try (Connection connection = dataSource.getConnection()) {

                {
                    List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                    dataFilters.add(new DataFilter("s", "s", DataTypeFilter.FILTER,
                            DataOperatorTypeFilter.ANY,
                            DataFormatTypeFilter.STRING,
                            Optional.of(
                                    " (res_code <> '00' OR res_code IS NULL) AND EXTRACT(YEAR FROM date_deduct) >= '2025' ")));

                    dataFilters.add(new DataFilter("sort_by_deduct_date", "date_deduct", DataTypeFilter.SORT,
                            Optional.of("DESC")));

                    tblFeeCharge = this.supportService.getCustomCount(connection, "BPAY_WEB.tbl_fee_charge",
                            dataFilters);

                }

            } catch (Exception e) {
                try (Connection connection = dataSource.getConnection()) {
                    if (connection != null) {
                        connection.rollback();
                    }
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                    throw e;
                }
                e.printStackTrace();
                throw e;
            } finally {
                try (Connection connection = dataSource.getConnection()) {
                    if (connection != null) {
                        connection.close();
                    }
                } catch (SQLException closeEx) {
                    closeEx.printStackTrace();
                }
            }
        }

        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                .setTimestamp()
                .setMethod(request.getMethod())
                .setPath(request.getRequestURI())
                .setStatus(HttpStatus.OK)
                .setMessage(String.join(",",
                        List.of("electrictServers", "inquiryBalanceLNSWaccount", "electrictTableServers",
                                "easyTaxAndLNSWlogCode9593",
                                "easyTaxAndLNSWlogs",
                                "electrictBankAccounts", "reverseMofLogs", "ttllFee", "tblFeeCharge",
                                "timeoutOperationNotSuccessLogs", "wipoFees", "autoDebitLogs", "reverseServiceLogs")))
                .setData(Map.ofEntries(
                        Map.entry("electrictServers", this.pingService.pingIps(electrictServers)),
                        Map.entry("easyTaxAndLNSWlogCode9593", easyTaxAndLNSWlogs9593),
                        Map.entry("inquiryBalanceLNSWaccount",
                                this.supportService.inquiryBalance("010750001630558001", "LAK")),
                        Map.entry("electrictTableServers", electrictTableServers),
                        Map.entry("easyTaxAndLNSWlogCode", easyTaxAndLNSWlogCode),
                        Map.entry("reverseMofLogs", reverseMofLogs),
                        Map.entry("ttllFee", ttllFee),
                        Map.entry("tblFeeCharge", tblFeeCharge),
                        Map.entry("timeoutOperationNotSuccessLogs", timeoutOperationNotSuccessLogs),
                        Map.entry("wipoFees", wipoFees),
                        Map.entry("autoDebitLogs", autoDebitLogs),
                        Map.entry("reverseServiceLogs", reverseServiceLogs),
                        Map.entry("electrictBankAccounts", electrictBankAccounts)))
                .getResponse());
    }

    @GetMapping("/execute")
    public ResponseEntity<Map<String, Object>> execute(HttpServletRequest request) throws Exception {

        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                .setTimestamp()
                .setMethod(request.getMethod())
                .setPath(request.getRequestURI())
                .setStatus(HttpStatus.OK)
                .setData(this.supportService.inquiryBalance("010750001630558001", "LAK"))
                .getResponse());
    }

    @GetMapping("/decodeOtToLaos")
    public ResponseEntity<Map<String, Object>> decodeOtToLaos(HttpServletRequest request,
            @RequestParam(name = "value", required = true) String value) throws Exception {

        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                .setTimestamp()
                .setMethod(request.getMethod())
                .setPath(request.getRequestURI())
                .setStatus(HttpStatus.OK)
                .setData(laoCoverteringHelper.otToLaos(value))
                .getResponse());
    }

    @GetMapping("/getAllTbWsTxnLogs")
    public ResponseEntity<Map<String, Object>> getAllTbWsTxnLogs(HttpServletRequest request,
            HttpServletResponse response,
            @RequestParam(name = "offset", required = false) Optional<String> offset,
            @RequestParam(name = "limit", required = false) Optional<String> limit,

            @RequestParam(name = "include_fields", required = false) Optional<List<String>> includeFields,
            @RequestParam(name = "exclude_fields", required = false) Optional<List<String>> excludeFields)
            throws Exception {

        List<DataFilter> dataFilters = new ArrayList<DataFilter>();

        dataFilters.add(new DataFilter("spe", "l.CONSUMER_NO", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.EQUAL,
                DataFormatTypeFilter.STRING,
                Optional.of("010350575")));

        if (limit.isPresent()) {
            dataFilters.add(new DataFilter("l", "limit", DataTypeFilter.LIMIT,
                    limit));
        }

        if (offset.isPresent()) {
            dataFilters.add(new DataFilter("o", "offset", DataTypeFilter.OFFSET,
                    offset));
        }

        HikariDataSource dataSource = hikariConnector.connectUatBpdr();
        try (Connection connection = dataSource.getConnection()) {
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
            try (Connection connection = dataSource.getConnection()) {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
                throw e;
            }
            e.printStackTrace();
            throw e;
        } finally {
            try (Connection connection = dataSource.getConnection()) {
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }

    }

    @GetMapping("/getTbServiceLogs")
    public ResponseEntity<Map<String, Object>> getTbServiceLogs(HttpServletRequest request,
            HttpServletResponse response,
            @RequestParam(name = "offset", required = false) Optional<String> offset,
            @RequestParam(name = "limit", required = false) Optional<String> limit,

            @RequestParam(name = "include_fields", required = false) Optional<List<String>> includeFields,
            @RequestParam(name = "exclude_fields", required = false) Optional<List<String>> excludeFields)
            throws Exception {

        List<DataFilter> dataFilters = new ArrayList<DataFilter>();

        dataFilters.add(new DataFilter("spe", "l.xref", DataTypeFilter.FILTER,
                DataOperatorTypeFilter.EQUAL,
                DataFormatTypeFilter.STRING,
                Optional.of("BONEB7PH8H5SV0RK")));

        if (limit.isPresent()) {
            dataFilters.add(new DataFilter("l", "limit", DataTypeFilter.LIMIT,
                    limit));
        }

        if (offset.isPresent()) {
            dataFilters.add(new DataFilter("o", "offset", DataTypeFilter.OFFSET,
                    offset));
        }

        HikariDataSource dataSource = hikariConnector.connectBpw();
        try (Connection connection = dataSource.getConnection()) {
            List<Map<String, Object>> data = this.supportService.getTbServiceLogs(connection, dataFilters,
                    includeFields,
                    excludeFields, QueryMode.SPECIFIC);

            Long totalCount = 0L;

            response.addHeader("X-total-length", totalCount.toString());

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setData(data)
                    .getResponse());

        } catch (Exception e) {
            try (Connection connection = dataSource.getConnection()) {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
                throw e;
            }
            e.printStackTrace();
            throw e;
        } finally {
            try (Connection connection = dataSource.getConnection()) {
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }

    }

    @GetMapping("/getTbProviders")
    public ResponseEntity<Map<String, Object>> getTbProviders(HttpServletRequest request,
            HttpServletResponse response,
            @RequestParam(name = "offset", required = false) Optional<String> offset,
            @RequestParam(name = "limit", required = false) Optional<String> limit,

            @RequestParam(name = "include_fields", required = false) Optional<List<String>> includeFields,
            @RequestParam(name = "exclude_fields", required = false) Optional<List<String>> excludeFields)
            throws Exception {

        List<DataFilter> dataFilters = new ArrayList<DataFilter>();

        if (limit.isPresent()) {
            dataFilters.add(new DataFilter("l", "limit", DataTypeFilter.LIMIT,
                    limit));
        }

        if (offset.isPresent()) {
            dataFilters.add(new DataFilter("o", "offset", DataTypeFilter.OFFSET,
                    offset));
        }

        HikariDataSource dataSource = hikariConnector.connectProdBpdr();
        try (Connection connection = dataSource.getConnection()) {
            List<Map<String, Object>> data = this.supportService.getTbProviders(connection, dataFilters,
                    includeFields,
                    excludeFields, QueryMode.SPECIFIC);

            Long totalCount = 0L;

            response.addHeader("X-total-length", totalCount.toString());

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setData(data)
                    .getResponse());

        } catch (Exception e) {
            try (Connection connection = dataSource.getConnection()) {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
                throw e;
            }
            e.printStackTrace();
            throw e;
        } finally {
            try (Connection connection = dataSource.getConnection()) {
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }

    }

    @GetMapping("/getTbProviderAccMappings")
    public ResponseEntity<Map<String, Object>> getTbProviderAccMappings(HttpServletRequest request,
            HttpServletResponse response,
            @RequestParam(name = "offset", required = false) Optional<String> offset,
            @RequestParam(name = "limit", required = false) Optional<String> limit,
            @RequestParam(name = "providerCode", required = false) Optional<String> providerCode,

            @RequestParam(name = "include_fields", required = false) Optional<List<String>> includeFields,
            @RequestParam(name = "exclude_fields", required = false) Optional<List<String>> excludeFields)
            throws Exception {

        List<DataFilter> dataFilters = new ArrayList<DataFilter>();
        if (providerCode.isPresent()) {
            dataFilters.add(new DataFilter("ppc", "p.provider_code", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.EQUAL,
                    DataFormatTypeFilter.STRING,
                    providerCode));
        }

        if (limit.isPresent()) {
            dataFilters.add(new DataFilter("l", "limit", DataTypeFilter.LIMIT,
                    limit));
        }

        if (offset.isPresent()) {
            dataFilters.add(new DataFilter("o", "offset", DataTypeFilter.OFFSET,
                    offset));
        }

        HikariDataSource dataSource = hikariConnector.connectBpw();
        try (Connection connection = dataSource.getConnection()) {
            List<Map<String, Object>> data = this.supportService.getTbProviderAccMappings(connection, dataFilters,
                    includeFields,
                    excludeFields, QueryMode.SPECIFIC);

            Long totalCount = 0L;

            response.addHeader("X-total-length", totalCount.toString());

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setData(data)
                    .getResponse());

        } catch (Exception e) {
            try (Connection connection = dataSource.getConnection()) {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
                throw e;
            }
            e.printStackTrace();
            throw e;
        } finally {
            try (Connection connection = dataSource.getConnection()) {
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }

    }

    @GetMapping("/generateRsa")
    public ResponseEntity<Map<String, Object>> generateRsa(HttpServletRequest request,
            HttpServletResponse response)
            throws Exception {

        this.rsaHelper.RSAKeyPairGenerator();

        this.rsaHelper.writeToFile("C:\\Users\\Administrator\\Desktop\\rainny_workspace\\static\\privateKey",
                this.rsaHelper.getPrivateKey().getEncoded());
        this.rsaHelper.writeToFile("C:\\Users\\Administrator\\Desktop\\rainny_workspace\\static\\publicKey",
                this.rsaHelper.getPublicKey().getEncoded());

        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                .setTimestamp()
                .setMethod(request.getMethod())
                .setPath(request.getRequestURI())
                .setStatus(HttpStatus.OK)
                .setData("Generated RSA keys successfully")
                .getResponse());

    }

    @GetMapping("/EXECUTE_PROCEDURE")
    public ResponseEntity<Map<String, Object>> EXECUTE_PROCEDURE(HttpServletRequest request,
            @RequestParam(name = "exSource", required = false) String exSource,
            @RequestParam(name = "xRef", required = false) String xRef,
            @RequestParam(name = "action", required = false) String action,
            @RequestParam(name = "providerCode", required = false) String providerCode,
            @RequestParam(name = "consumerNo", required = false) String consumerNo,
            @RequestParam(name = "case") String _case,
            @RequestParam(name = "connector") String connector,
            HttpServletResponse response)
            throws Exception {

        Object data = null;

        HikariDataSource dataSource = null;

        switch (connector.toUpperCase()) {
            case "BPDB":
                dataSource = hikariConnector.connectProdBpdr();
                break;
            case "BPW":
                dataSource = hikariConnector.connectBpw();
                break;

            default:
                throw new HttpException("connector is not found", HttpStatus.BAD_REQUEST);
        }

        try (Connection connection = dataSource.getConnection()) {

            switch (_case.toUpperCase()) {
                case "SP_BPAY_CHECK_XREF_DUPLICATE":
                    data = this.bpService.SP_BPAY_CHECK_XREF_DUPLICATE(connection, exSource, xRef, action);
                    break;

                case "SP_VILIDATE_EXSOURCE":
                    data = this.bpService.SP_VILIDATE_EXSOURCE(connection, exSource);
                    break;

                case "SP_GET_PROVIDER_CODE":
                    data = this.bpService.SP_GET_PROVIDER_CODE(connection, providerCode);
                    break;

                case "SP_BAL_INQ_DATE":
                    data = this.bpService.SP_BAL_INQ_DATE(connection, consumerNo, providerCode);
                    break;

                default:
                    throw new HttpException("case is not found", HttpStatus.BAD_REQUEST);
            }

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setData(data)
                    .getResponse());

        } catch (Exception e) {
            try (Connection connection = dataSource.getConnection()) {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
                throw e;
            }
            e.printStackTrace();
            throw e;
        } finally {
            try (Connection connection = dataSource.getConnection()) {
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }
    }

}
package com.bp.billWeb.controllers;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.io.FileUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;

import com.bp.billWeb.Application;
import com.bp.billWeb.builders.ResponseBuilder;
import com.bp.billWeb.configs.AppPropertiesConfig;
import com.bp.billWeb.configs.BillPropertiesConfig;
import com.bp.billWeb.connectors.HikariConnector;
import com.bp.billWeb.dto.CreateComparisonDto;
import com.bp.billWeb.dto.bill.DownloadTelecomZip;
import com.bp.billWeb.dto.billReconcile.CheckIncorrectDataDto;
import com.bp.billWeb.dto.billReconcile.CheckTelecomDataDto;
import com.bp.billWeb.dto.billReconcile.CheckTelecomPendingDataDto;
import com.bp.billWeb.dto.billReconcile.CheckUploadedFileDto;
import com.bp.billWeb.dto.billReconcile.MarkTelecomDto;
import com.bp.billWeb.exceptions.HttpException;
import com.bp.billWeb.filter.WithAuthentication;
import com.bp.billWeb.handlers.CustomBinaryWebSocketHandler;
import com.bp.billWeb.handlers.CustomTextWebSocketHandler;
import com.bp.billWeb.helpers.query.DataFilter;
import com.bp.billWeb.helpers.query.DataFormatTypeFilter;
import com.bp.billWeb.helpers.query.DataOperatorTypeFilter;
import com.bp.billWeb.helpers.query.DataTypeFilter;
import com.bp.billWeb.helpers.query.SeperatorFilter;
import com.bp.billWeb.models.PartnerMappedColumn;
import com.bp.billWeb.models.QueryMode;
import com.bp.billWeb.models.Session;
import com.bp.billWeb.models.projectors.CheckPointProjector;
import com.bp.billWeb.services.BillPayInternalService;
import com.bp.billWeb.services.BillRegisterService;
import com.bp.billWeb.services.BillService;
import com.bp.billWeb.services.ExcelService;
import com.bp.billWeb.services.FileIOService;
import com.bp.billWeb.services.WebSocketSessionManagerService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController()
@RequestMapping("${api-prefix}")
@Validated
public class BillController {

    private final BillRegisterService billRegisterService;

    private final BillPropertiesConfig billPropertiesConfig;

    private final WebSocketHandler customBinaryWebSocket;

    private final BillPayInternalService billPayInternalService;

    private final AuthController authController;

    private final Application application;

    private final AppPropertiesConfig appPropertiesConfig;

    private final Long MAX_FILE_SIZE = (long) 20 * 1024 * 1024;

    @Autowired
    private BillService billService;

    @Autowired
    private WebSocketSessionManagerService webSocketSessionManagerService;

    @Autowired
    private HikariConnector hikariConnector;

    @Autowired
    private FileIOService fileIOService;

    @Autowired
    private ExcelService excelService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CustomTextWebSocketHandler customTextWebSocketHandler;

    @Autowired
    private CustomBinaryWebSocketHandler customBinaryWebSocketHandler;

    BillController(AppPropertiesConfig appPropertiesConfig, Application application, AuthController authController,
            BillPayInternalService billPayInternalService, WebSocketHandler customBinaryWebSocket,
            BillPropertiesConfig billPropertiesConfig, BillRegisterService billRegisterService) {
        this.appPropertiesConfig = appPropertiesConfig;
        this.application = application;
        this.authController = authController;
        this.billPayInternalService = billPayInternalService;
        this.customBinaryWebSocket = customBinaryWebSocket;
        this.billPropertiesConfig = billPropertiesConfig;
        this.billRegisterService = billRegisterService;
    }

    @SuppressWarnings("unchecked")
    @PostMapping("/reconciles/check")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> check(HttpServletRequest request,
            HttpServletResponse response, @Valid @RequestBody CreateComparisonDto inputDto,
            @RequestParam(name = "partner_name", required = true) Optional<String> partnerName,
            @RequestParam(name = "offset", required = false) Optional<String> offset,
            @RequestParam(name = "limit", required = false) Optional<String> limit,
            @RequestParam(name = "include_fields", required = false) Optional<List<String>> includeFields,
            @RequestParam(name = "exclude_fields", required = false) Optional<List<String>> excludeFields)
            throws Exception {

        WebSocketSession dataSession = this.webSocketSessionManagerService.getSession("dataSession");

        Map<String, Object> attributes = dataSession.getAttributes();

        int count = 0;

        if (dataSession != null) {
            count = attributes.containsKey("count") ? (int) attributes.get("count") + 1 : 1;
            attributes.put("count", count);

        }

        attributes.put(String.format("checking_%s", count),
                1);

        this.customTextWebSocketHandler
                .sendTextMessageToUser(
                        webSocketSessionManagerService.getSession("dataSession"),
                        String.valueOf(this.objectMapper.writeValueAsString(attributes)));

        Session draftSession = request.getAttribute("activeSession") != null
                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                : new Session();

        CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                new TypeReference<CheckPointProjector>() {
                });

        try {
            if (partnerName.get().isEmpty()) {
                throw new Exception("error");
            }
        } catch (Exception e) {
            throw new HttpException("The partner name is not given",
                    HttpStatus.BAD_REQUEST);
        }

        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();

            List<DataFilter> dataFilters = new ArrayList<DataFilter>();

            dataFilters.add(new DataFilter("partner_name", "itr.pvdid", DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.EQUAL,
                    DataFormatTypeFilter.STRING,
                    partnerName));

            dataFilters.add(new DataFilter("txtime_between", "itr.txtime",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.ANY,
                    DataFormatTypeFilter.STRING, SeperatorFilter.AND,
                    Optional.of(String.format("itr.txtime BETWEEN '%s' AND '%s'", inputDto.getStartDate(),
                            inputDto.getEndDate()))));

            List<Map<String, Object>> baseReconciles = this.billService.getComparedReconcile(connection,
                    dataFilters,
                    includeFields,
                    excludeFields, new String[] {}, QueryMode.SPECIFIC);

            int baseReconcileCount = baseReconciles.size();
            int rowCount = 1;
            double percentage = 0;

            String[] columns = new String[] { "no", "trxno", "txtime", "cusid", "custype", "txamt", "pvdid", "res_code",
                    "res_des" };

            {

                try (Workbook workbook = new XSSFWorkbook();) {
                    {
                        if (baseReconciles.size() > 0) {
                            Sheet sheet = workbook.createSheet("Matches");

                            Row headerRow = sheet.createRow(0);
                            for (int i = 0; i < columns.length; i++) {
                                headerRow.createCell(i).setCellValue(columns[i]);
                            }

                            int rowNum = 1;
                            int index = 0;
                            for (Map<String, Object> data : baseReconciles) {

                                if (!dataSession.isOpen()) {
                                    dataSession.close();
                                    break;
                                }

                                Row row = sheet.createRow(rowNum++);
                                if (index == 0) {
                                    for (int i = 0; i < columns.length; i++) {
                                        headerRow.createCell(i).setCellValue(columns[i]);
                                        sheet.autoSizeColumn(i);
                                    }
                                }

                                for (int i = 0; i < columns.length; i++) {
                                    this.fileIOService.setCellValueDynamically(row.createCell(i),
                                            !columns[i].equals("no") ? data.get(columns[i]) : index + 1);
                                }

                                index++;
                                rowCount++;
                                percentage = ((double) rowCount / baseReconcileCount) * 100;

                                percentage = percentage >= 100 ? 99 : percentage;

                            }

                            if (dataSession.isOpen()) {
                                byte[] excelBytes = this.fileIOService.writeExcelByteArray(workbook);

                                attributes.put(String.format("checking_%s", count),
                                        99);

                                this.customTextWebSocketHandler
                                        .sendTextMessageToUser(
                                                webSocketSessionManagerService.getSession("dataSession"),
                                                String.valueOf(this.objectMapper.writeValueAsString(attributes)));

                                this.customBinaryWebSocketHandler
                                        .sendBinaryMessageToUser(
                                                webSocketSessionManagerService.getSession("fileSession"),
                                                excelBytes);

                                attributes.put(String.format("checking_%s", count),
                                        100);

                                this.customTextWebSocketHandler
                                        .sendTextMessageToUser(webSocketSessionManagerService.getSession("dataSession"),
                                                String.valueOf(this.objectMapper.writeValueAsString(attributes)));
                            }

                        }

                    }

                } catch (Exception e) {
                    ;
                }

            }

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setMessage("Imported successfully")
                    .getResponse());

        } catch (

        Exception e) {
            System.out.println(e);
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

    @PostMapping("/reconciles/import-files")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> importFiles(HttpServletRequest request,
            HttpServletResponse response,
            @RequestParam(name = "partner_name", required = true) Optional<String> partnerName,
            @RequestParam(name = "file") MultipartFile file,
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

        WebSocketSession fileSession = webSocketSessionManagerService.getSession("fileComparingSessionId");
        WebSocketSession dataSession = webSocketSessionManagerService.getSession("dataComparingSessionId");

        if (fileSession != null) {
            fileSession.getAttributes().put("fileComparingSessionId", activeSession.getUserId());
        }

        if (dataSession != null) {
            dataSession.getAttributes().put("dataComparingSessionId", activeSession.getUserId());
        }

        try {
            if (partnerName.get().isEmpty()) {
                throw new Exception("error");
            }
        } catch (Exception e) {
            throw new HttpException("The partner name is not given",
                    HttpStatus.BAD_REQUEST);
        }

        if (partnerName.isPresent()) {
            dataFilters.add(new DataFilter("f1", "tpmc.partner_name",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.LIKE,
                    DataFormatTypeFilter.STRING, partnerName));
        }

        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            List<Map<String, Object>> basePartnerMappedColumns = this.billService.getPartnerMappedColumns(connection,
                    dataFilters,
                    includeFields,
                    excludeFields, QueryMode.SPECIFIC);

            Set<PartnerMappedColumn> partnerMappedColumns = this.objectMapper.convertValue(basePartnerMappedColumns,
                    new TypeReference<Set<PartnerMappedColumn>>() {

                    });

            Map<String, List<PartnerMappedColumn>> mappingMap = new HashMap<>();

            for (PartnerMappedColumn partnerMappedColumn : partnerMappedColumns) {
                // Get the column name
                String columnName = partnerMappedColumn.getColumnName();

                mappingMap.computeIfAbsent(columnName, k -> new ArrayList<>()).add(partnerMappedColumn);
            }

            File[] folders = new File[] {
                    Paths.get("C:\\Users\\Administrator\\Desktop\\rainny_workspace\\static\\imported-files",
                            partnerName.get().toLowerCase()).toFile() };

            List<List<Map<String, Object>>> baseImportedFileData = new ArrayList<>();
            List<List<Map<String, Object>>> importedFileData = new ArrayList<>();
            List<List<Map<String, Object>>> duplicatedImportedFileData = new ArrayList<>();
            Map<String, Object> telecomResult = new HashMap<>();

            for (int h = 0; h < folders.length; h++) {
                File folder = folders[h];
                try {
                    folder.mkdirs();
                } catch (Exception e) {
                    ;
                }

                Path filePath = folder.toPath().resolve(file.getOriginalFilename());
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                String destinationPath = Paths
                        .get("C:\\Users\\Administrator\\Desktop\\rainny_workspace\\static\\finalize-files",
                                folder.getName())
                        .toString();

                this.fileIOService.extractAll(
                        Paths.get("C:\\Users\\Administrator\\Desktop\\rainny_workspace\\static\\imported-files",
                                folder.getName()).toString(),
                        destinationPath);

                File[] excelFiles = this.fileIOService
                        .readExcelFiles(destinationPath);

                for (int i = 0; i < excelFiles.length; i++) {
                    if (excelFiles[i].getName().endsWith(".xlsx") || excelFiles[i].getName().endsWith(".xls")) {
                        baseImportedFileData.add(
                                this.fileIOService.getRowFromExcelFile(excelFiles[i].getAbsolutePath(), mappingMap));
                    }

                    if (excelFiles[i].getName().endsWith(".csv")) {
                        baseImportedFileData
                                .add(this.fileIOService.getRowFromCSVFile(excelFiles[i].getAbsolutePath(), mappingMap));
                    }
                }

                for (int j = 0; j < baseImportedFileData.size(); j++) {
                    Set<Map<String, Object>> seen = new HashSet<>();
                    List<Map<String, Object>> list = new ArrayList<>();
                    List<Map<String, Object>> duplicatedList = new ArrayList<>();
                    for (Map<String, Object> row : baseImportedFileData.get(j)) {
                        if (seen.contains(row)) {
                            row.put("status", "duplicated");
                            duplicatedList.add(row);
                        } else {
                            row.put("is_matched", 1);
                            seen.add(row);
                        }
                        list.add(row);
                    }

                    importedFileData.add(list);
                    duplicatedImportedFileData.add(duplicatedList);

                }

                List<String> columns = new ArrayList<>(
                        mappingMap.values().stream()
                                .flatMap(List::stream)
                                .map(PartnerMappedColumn::getMappedColumnName)
                                .distinct()
                                .collect(Collectors.toList()));

                columns.add("file_name");
                columns.add("is_matched");
                columns.add("description");
                columns.add("status");
                columns.add("created_at");
                columns.add("updated_at");

                this.fileIOService.insertBatch(connection, "tb_telecom_reconcile",
                        columns,
                        importedFileData);

                Map<String, Object> telecomItem = new HashMap<>();

                telecomItem.put("partner_name", partnerName.get().toLowerCase());
                telecomItem.put("total_length", baseImportedFileData.get(h).size());
                telecomItem.put("duplicated_length", duplicatedImportedFileData.get(h).size());
                telecomResult.put(folder.getName().toString(), telecomItem);

                FileUtils.cleanDirectory(
                        Paths.get("C:\\Users\\Administrator\\Desktop\\rainny_workspace\\static\\imported-files",
                                folder.getName().toString()).toFile());

                FileUtils.cleanDirectory(
                        Paths.get("C:\\Users\\Administrator\\Desktop\\rainny_workspace\\static\\finalize-files",
                                folder.getName().toString()).toFile());

            }

            List<DataFilter> reconDataFilters = new ArrayList<>();

            Long baseCountReconcile = this.billService.getCountComparedReconcile(connection, reconDataFilters,
                    Optional.of(List.of()),
                    Optional.of(List.of()), new String[] {}, QueryMode.ALL);

            String queryCheckingMatchReconcile = "INNER JOIN tb_telecom_reconcile ttr ON ttr.trxno = itr.trxno AND itr.res_code != '00'";

            List<Map<String, Object>> comparedReconcile = this.billService.getComparedReconcile(connection,
                    reconDataFilters,
                    Optional.of(List.of()),
                    Optional.of(List.of()), new String[] { queryCheckingMatchReconcile }, QueryMode.ALL);

            Long countComparedReconcile = this.billService.getCountComparedReconcile(connection, reconDataFilters,
                    Optional.of(List.of()),
                    Optional.of(List.of()), new String[] { queryCheckingMatchReconcile }, QueryMode.ALL);

            double percentage = 0;

            try (Workbook workbook = new XSSFWorkbook();) {

                String[] columns = new String[] { "no", "trxno", "txtime", "cusid", "custype", "txamt", "pvdid",
                        "res_code" };

                {
                    if (comparedReconcile.size() > 0) {
                        Sheet sheet = workbook.createSheet("Matches");

                        Row headerRow = sheet.createRow(0);
                        for (int i = 0; i < columns.length; i++) {
                            headerRow.createCell(i).setCellValue(columns[i]);
                        }

                        int rowNum = 1;
                        int index = 0;
                        int rowCount = 1;
                        for (Map<String, Object> data : comparedReconcile) {
                            Row row = sheet.createRow(rowNum++);
                            for (int i = 0; i < columns.length; i++) {
                                headerRow.createCell(i).setCellValue(columns[i]);
                                this.fileIOService.setCellValueDynamically(row.createCell(i),
                                        !columns[i].equals("no") ? data.get(columns[i]) : index + 1);
                            }
                            percentage = (rowCount / countComparedReconcile) * 100;

                            Map<String, Object> eventWebSocket = new HashMap<>();
                            eventWebSocket.put("name", "comparing");
                            eventWebSocket.put("percentage", percentage);

                            this.customTextWebSocketHandler
                                    .sendTextMessageToUser(
                                            webSocketSessionManagerService.getSession("dataComparingSessionId"),
                                            String.valueOf(this.objectMapper.writeValueAsString(eventWebSocket)));
                            index++;
                        }

                        for (int i = 0; i < columns.length; i++) {
                            sheet.autoSizeColumn(i);
                        }

                        byte[] reconBytes = this.fileIOService.writeExcelByteArray(workbook);

                        this.customBinaryWebSocketHandler
                                .sendBinaryMessageToUser(
                                        webSocketSessionManagerService.getSession("fileComparingSessionId"),
                                        reconBytes);

                    }

                }

            }

            Map<String, Object> result = new LinkedHashMap<>();

            int partnerReconcilelength = importedFileData.stream().mapToInt(List::size).sum();

            result.put("partner_name", partnerName.get());
            result.put("telecom_partner_reconcile_length", partnerReconcilelength);
            result.put("telecom_mismatch_length", countComparedReconcile);
            /*
             * result.put("telecom_mismatch_amount",
             * mismatches.stream().map(v -> new
             * BigDecimal(v.get("txamt").toString())).reduce(BigDecimal.ZERO,
             * BigDecimal::add));
             */

            {
                String sql = "TRUNCATE TABLE tb_telecom_reconcile";
                try (PreparedStatement cs = connection.prepareStatement(sql)) {

                    cs.execute();

                } catch (Exception e) {
                    throw e;
                }
            }

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setData(result)
                    .getResponse());

        } catch (

        Exception e) {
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

    @PostMapping("/reconciles/incorrect-data")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> getIncorrectData(HttpServletRequest request,
            HttpServletResponse response,
            @Valid @RequestBody CheckIncorrectDataDto inputDto) throws Exception {
        try {
            Map<String, Object> data = this.billService.getIncorrectData(inputDto);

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

    @PostMapping("/reconciles/telecom-data")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> getTelecomData(HttpServletRequest request,
            HttpServletResponse response,
            @Valid @RequestBody CheckTelecomDataDto inputDto) throws Exception {
        try {
            Map<String, Object> data = this.billService.getTelecomData(inputDto);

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

    @PostMapping("/reconciles/mark-as-success")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> markAsSuccess(HttpServletRequest request,
            HttpServletResponse response,
            @Valid @RequestBody MarkTelecomDto[] inputDto) throws Exception {
        try {
            Map<String, Object> data = this.billService.markTelecomAsSuccess(inputDto);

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

    @PostMapping("/reconciles/mark-as-refund")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> markAsRefund(HttpServletRequest request,
            HttpServletResponse response,
            @Valid @RequestBody MarkTelecomDto[] inputDto) throws Exception {
        try {
            Map<String, Object> data = this.billService.markTelecomAsRefund(inputDto);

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

    @PostMapping("/reconciles/telecom-pending-data")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> getTelecomPendingData(HttpServletRequest request,
            HttpServletResponse response,
            @Valid @RequestBody CheckTelecomPendingDataDto inputDto) throws Exception {
        try {
            Map<String, Object> data = this.billService.getTelecomPendingData(inputDto);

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

    @PostMapping("/reconciles/uploaded-files")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> getUploadedFiles(HttpServletRequest request,
            HttpServletResponse response,
            @Valid @RequestBody CheckUploadedFileDto inputDto) throws Exception {
        try {
            List<Map<String, Object>> data = this.billService.getUploadedFileData(inputDto);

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

    @PostMapping("/reconciles/import-files2")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> importFiles(HttpServletRequest request,
            HttpServletResponse response,
            @RequestParam("provider") String provider, @RequestParam("file") MultipartFile file)
            throws Exception {
        try {
            Boolean data = this.billService.importFiles(provider, file);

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

    @PostMapping("/telecom/download-zip")
    @WithAuthentication
    public ResponseEntity<byte[]> telecomDownloadZip(HttpServletRequest request,
            HttpServletResponse response,
            @Valid @RequestBody DownloadTelecomZip inputDto)
            throws Exception {
        try {

            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.setContentType(MediaType.valueOf("application/zip"));
            responseHeaders.setContentDispositionFormData("attachment", "file.zip");

            return ResponseEntity.status(HttpStatus.OK).headers(responseHeaders)
                    .body((byte[]) this.billService.downloadTelecomZip(inputDto).get("content"));

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }

    }
}
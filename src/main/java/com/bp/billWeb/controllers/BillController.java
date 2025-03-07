package com.bp.billWeb.controllers;

import java.io.File;
import java.math.BigDecimal;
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

import com.bp.billWeb.builders.ResponseBuilder;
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
import com.bp.billWeb.helpers.query.DataFilter;
import com.bp.billWeb.helpers.query.DataFormatTypeFilter;
import com.bp.billWeb.helpers.query.DataOperatorTypeFilter;
import com.bp.billWeb.helpers.query.DataTypeFilter;
import com.bp.billWeb.models.PartnerMappedColumn;
import com.bp.billWeb.models.QueryMode;
import com.bp.billWeb.models.Reconcile;
import com.bp.billWeb.services.BillService;
import com.bp.billWeb.services.ExcelService;
import com.bp.billWeb.services.FileIOService;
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

    private final Long MAX_FILE_SIZE = (long) 20 * 1024 * 1024;

    @Autowired
    private BillService billService;

    @Autowired
    private HikariConnector hikariConnector;

    @Autowired
    private FileIOService fileIOService;

    @Autowired
    private ExcelService excelService;

    @Autowired
    private ObjectMapper objectMapper;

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

        List<DataFilter> dataFilters = new ArrayList<DataFilter>();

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

            List<List<Map<String, Object>>> baseResult = new ArrayList<>();
            List<List<Map<String, Object>>> result = new ArrayList<>();
            List<List<Map<String, Object>>> duplicatedResult = new ArrayList<>();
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
                        baseResult.add(
                                this.fileIOService.getRowFromExcelFile(excelFiles[i].getAbsolutePath(), mappingMap));
                    }

                    if (excelFiles[i].getName().endsWith(".csv")) {
                        baseResult
                                .add(this.fileIOService.getRowFromCSVFile(excelFiles[i].getAbsolutePath(), mappingMap));
                    }
                }

                for (int j = 0; j < baseResult.size(); j++) {
                    Set<Map<String, Object>> seen = new HashSet<>();
                    List<Map<String, Object>> list = new ArrayList<>();
                    List<Map<String, Object>> duplicatedList = new ArrayList<>();
                    for (Map<String, Object> row : baseResult.get(j)) {
                        if (seen.contains(row)) {
                            row.put("status", "duplicated");
                            duplicatedList.add(row);
                        } else {
                            seen.add(row);
                        }
                        list.add(row);
                    }

                    result.add(list);
                    duplicatedResult.add(duplicatedList);

                }

                List<String> columns = new ArrayList<>(
                        mappingMap.values().stream()
                                .flatMap(List::stream)
                                .map(PartnerMappedColumn::getMappedColumnName)
                                .distinct()
                                .collect(Collectors.toList()));

                columns.add("file_name");
                columns.add("status");
                columns.add("created_at");
                columns.add("updated_at");

                this.fileIOService.insertBatch(connection, "tb_telecom_reconcile",
                        columns,
                        result);

                Map<String, Object> telecomItem = new HashMap<>();

                telecomItem.put("partner_name", partnerName.get().toLowerCase());
                telecomItem.put("total_length", baseResult.get(h).size());
                telecomItem.put("duplicated_length", duplicatedResult.get(h).size());
                telecomResult.put(folder.getName().toString(), telecomItem);

                FileUtils.cleanDirectory(
                        Paths.get("C:\\Users\\Administrator\\Desktop\\rainny_workspace\\static\\imported-files",
                                folder.getName().toString()).toFile());

            }

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setData(telecomResult)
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

    @PostMapping("/reconciles/compare")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> compare(HttpServletRequest request,
            HttpServletResponse response, @Valid @RequestBody CreateComparisonDto inputDto,
            @RequestParam(name = "partner_name", required = true) Optional<String> partnerName,
            @RequestParam(name = "offset", required = false) Optional<String> offset,
            @RequestParam(name = "limit", required = false) Optional<String> limit,
            @RequestParam(name = "include_fields", required = false) Optional<List<String>> includeFields,
            @RequestParam(name = "exclude_fields", required = false) Optional<List<String>> excludeFields)
            throws Exception {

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

            {
                String sql = "INSERT INTO tb_inx_trx_req_comparison (SELECT * FROM inx_trx_req itr WHERE itr.pvdid = ? AND itr.txtime BETWEEN ? AND ?)";
                int insertedRows = 0;
                try (PreparedStatement cs = connection.prepareStatement(sql)) {

                    cs.setObject(1, partnerName.get());
                    cs.setObject(2, inputDto.getStartDate());
                    cs.setObject(3, inputDto.getEndDate());

                    insertedRows = cs.executeUpdate();

                } catch (Exception e) {
                    throw e;
                }
            }

            List<DataFilter> dataFilters = new ArrayList<DataFilter>();

            List<Map<String, Object>> baseComparisonReconciles = this.billService.getComparisonReconcile(connection,
                    dataFilters,
                    includeFields,
                    excludeFields, QueryMode.SPECIFIC);

            List<Reconcile> comparisonReconciles = this.objectMapper.convertValue(baseComparisonReconciles,
                    new TypeReference<List<Reconcile>>() {

                    }).stream().toList();

            List<Map<String, Object>> baseTelecomReconciles = this.billService.getTelecomReconciles(connection,
                    dataFilters,
                    includeFields,
                    excludeFields, QueryMode.SPECIFIC);

            List<Reconcile> telecomReconciles = this.objectMapper.convertValue(baseTelecomReconciles,
                    new TypeReference<List<Reconcile>>() {

                    }).stream().toList();

            Set<Integer> trxnoSet2 = comparisonReconciles.stream()
                    .map(Reconcile::getTrxno)
                    .collect(Collectors.toSet());

            List<Reconcile> matches = telecomReconciles.stream()
                    .filter(c -> trxnoSet2.contains(c.getTrxno()))
                    .collect(Collectors.toList());

            List<Reconcile> mismatches = telecomReconciles.stream()
                    .filter(c -> !trxnoSet2.contains(c.getTrxno()))
                    .collect(Collectors.toList());

            Map<String, Object> result = new LinkedHashMap<>();

            result.put("partner_name", partnerName.get());
            result.put("telecom_bcel_reconcile_length", comparisonReconciles.size());
            result.put("telecom_partner_reconcile_length", telecomReconciles.size());
            result.put("telecom_match_length", matches.size());
            result.put("telecom_mismatch_length", mismatches.size());
            result.put("telecom_mismatch_amount",
                    mismatches.stream().map(Reconcile::getTxamt).reduce(BigDecimal.ZERO, BigDecimal::add));
            result.put("telecom_mismatch_result", mismatches);

            {
                String sql = "TRUNCATE TABLE tb_inx_trx_req_comparison";
                try (PreparedStatement cs = connection.prepareStatement(sql)) {

                    cs.execute();

                } catch (Exception e) {
                    throw e;
                }
            }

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
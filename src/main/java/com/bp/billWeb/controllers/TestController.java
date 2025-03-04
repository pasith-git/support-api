package com.bp.billWeb.controllers;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.socket.WebSocketSession;

import com.bp.billWeb.connectors.HikariConnector;
import com.bp.billWeb.filter.WithAuthentication;
import com.bp.billWeb.handlers.CustomBinaryWebSocketHandler;
import com.bp.billWeb.handlers.CustomTextWebSocketHandler;
import com.bp.billWeb.models.QueryMode;
import com.bp.billWeb.models.Session;
import com.bp.billWeb.models.projectors.CheckPointProjector;
import com.bp.billWeb.services.ExcelService;
import com.bp.billWeb.services.FileIOService;
import com.bp.billWeb.services.MenuService;
import com.bp.billWeb.services.WebSocketSessionManagerService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("${api-prefix}/test")
@Validated
public class TestController {

    @Autowired
    private WebSocketSessionManagerService webSocketSessionManagerService;

    @Autowired
    private HikariConnector hikariConnector;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ExcelService excelService;

    @Autowired
    private CustomTextWebSocketHandler customTextWebSocketHandler;

    @Autowired
    private CustomBinaryWebSocketHandler customBinaryWebSocketHandler;

    @Autowired
    private MenuService menuService;

    @Autowired
    private FileIOService fileIOService;

    @GetMapping("/excel2")
    @WithAuthentication
    public ResponseEntity<Object> getExcel2(HttpServletRequest request, HttpServletResponse response)
            throws Exception {

        IOUtils.setByteArrayMaxOverride(300_000_000);

        Session draftSession = request.getAttribute("activeSession") != null
                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                : new Session();

        CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                new TypeReference<CheckPointProjector>() {
                });

        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            List<Map<String, Object>> data = new ArrayList<>();
            connection = dataSource.getConnection();

            /*
             * List<Map<String, Object>> result = this.menuService.getAll(List.of(),
             * Optional.of(List.of()),
             * Optional.of(List.of()), QueryMode.ALL);
             */

            /*
             * this.fileIOService.saveExcelFile(result,
             * "C:\\Users\\Administrator\\Desktop\\rainny_workspace\\static\\excel",
             * "test.xlsx");
             */
            WebSocketSession session = webSocketSessionManagerService.getSession("sessionId");

            if (session != null) {
                session.getAttributes().put("sessionId", activeSession.getUserId());
            }

            int BATCH_SIZE = 10000;
            int MAX_ROWS = 999999;
            int offset = 0;
            int totalFetchedRows = 0;
            int index = 0;

            /*
             * this.fileIOService.extractAllZips(
             * "C:\\\\Users\\\\Administrator\\\\Desktop\\\\rainny_workspace\\\\static\\\\zip-files"
             * );
             */

            /*
             * 
             * ] excelFiles = this.fileIOService.readExcelFile(
             * 
             * *
             * 
             * *
             * or (File excelFile : excelFiles) {
             * 
             * 
             * *
             * fileIOService.insertBatch(connection, "unitels_nee",
             * 
             * ype", "res_des", "res
             * d",
             * 
             * "res_code", "txamt"),
             * result);
             */

            return ResponseEntity.ok()
                    /*
                     * .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=data.xlsx")
                     * .contentType(MediaType.APPLICATION_OCTET_STREAM)
                     */
                    .body("hello world");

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

    @GetMapping("/excel")
    @WithAuthentication
    public ResponseEntity<Object> getExcel(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        Session draftSession = request.getAttribute("activeSession") != null
                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                : new Session();

        CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                new TypeReference<CheckPointProjector>() {
                });

        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {

            List<Map<String, Object>> data = new ArrayList<>();
            connection = dataSource.getConnection();

            WebSocketSession fileSession = webSocketSessionManagerService.getSession("fileSessionId");
            WebSocketSession dataSession = webSocketSessionManagerService.getSession("dataSessionId");

            if (fileSession != null) {
                fileSession.getAttributes().put("fileSessionId", activeSession.getUserId());
            }

            if (dataSession != null) {
                dataSession.getAttributes().put("dataSessionId", activeSession.getUserId());
            }

            int BATCH_SIZE = 999999;
            int MAX_ROWS = 999999;
            int offset = 0;
            int totalFetchedRows = 0;
            double percentage = 1;
            int cellIndex = 0;
            int rowNum = 1;

            Map<String, Object> firstMap = new HashMap<>();

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Data");
            Row headerRow = sheet.createRow(0);

            String query = "SELECT JSON_OBJECT('trxno', itr.trxno, 'txtime', itr.txtime, 'cusid',itr.cusid, 'txamt', itr.txamt, 'custype', itr.custype) FROM unitels_nee itr LIMIT ? OFFSET ?";

            try (PreparedStatement ps = connection
                    .prepareStatement(
                            query);) {
                while (totalFetchedRows < MAX_ROWS) {
                    ps.setFetchSize(1000);
                    ps.setInt(1, BATCH_SIZE);
                    ps.setInt(2, offset);
                    try (ResultSet resultSet = ps.executeQuery()) {
                        int rowCount = 0;
                        List<Map<String, Object>> batchSizeData = new ArrayList<>();
                        while (resultSet.next()) {
                            Map<String, Object> item = objectMapper.readValue(resultSet.getString(1),
                                    new TypeReference<Map<String, Object>>() {

                                    });
                            data.add(item);
                            batchSizeData.add(item);
                            rowCount++;

                            if (firstMap.size() == 0) {
                                firstMap = data.get(0);
                                for (String header : firstMap.keySet()) {
                                    headerRow.createCell(cellIndex++).setCellValue(header);
                                }
                                for (int i = 0; i < firstMap.size(); i++) {
                                    sheet.autoSizeColumn(i);
                                }
                            }

                            Row row = sheet.createRow(rowNum++);

                            cellIndex = 0;
                            for (Map.Entry<String, Object> entry : firstMap.entrySet()) {
                                Cell cell = row.createCell(cellIndex++);
                                Object value = item.get(entry.getKey());
                                this.fileIOService.setCellValueDynamically(cell, value);
                            }

                            totalFetchedRows = rowCount;

                            percentage = ((double) totalFetchedRows / MAX_ROWS) * 100;

                            this.customTextWebSocketHandler
                                    .sendTextMessageToUser(webSocketSessionManagerService.getSession("dataSessionId"),
                                            String.valueOf(percentage));

                        }

                        if (rowCount < BATCH_SIZE) {
                            break;
                        }

                        offset += BATCH_SIZE;

                    } catch (Exception e) {
                        throw e;
                    }

                }

            } catch (Exception e) {
                throw e;
            }

            byte[] excelBytes = this.fileIOService.writeExcelByteArray(workbook, data);

            this.customBinaryWebSocketHandler
                    .sendBinaryMessageToUser(webSocketSessionManagerService.getSession("fileSessionId"), excelBytes);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=data.xlsx")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(excelBytes);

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

    @GetMapping("/socket")
    @WithAuthentication
    public ResponseEntity<byte[]> getAll(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        Session draftSession = request.getAttribute("activeSession") != null
                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                : new Session();

        CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                new TypeReference<CheckPointProjector>() {
                });

        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {

            List<Map<String, Object>> data = new ArrayList<>();
            connection = dataSource.getConnection();

            try (PreparedStatement ps = connection
                    .prepareStatement(
                            """
                                    SELECT JSON_OBJECT('transID', itr.trxno, 'Date', itr.txtime, 'Phone_no', itr.cusid, 'Amount', itr.txamt, 'Type',
                                                     itr.custype, 'Provider', itr.pvdid) FROM reconcile itr LIMIT 10000""");) {
                ps.setFetchSize(1000);
                try (ResultSet resultSet = ps.executeQuery()) {
                    while (resultSet.next()) {
                        Map<String, Object> item = objectMapper.readValue(resultSet.getString(1),
                                new TypeReference<Map<String, Object>>() {

                                });
                        data.add(item);
                    }
                } catch (Exception e) {
                    throw e;
                }

            } catch (Exception e) {
                throw e;
            }

            WebSocketSession session = webSocketSessionManagerService.getSession("sessionId");

            if (session != null) {
                session.getAttributes().put("sessionId", activeSession.getUserId());
            }

            byte[] excelBytes = excelService.generateExcel(data);
            this.customBinaryWebSocketHandler
                    .sendBinaryMessageToUser(webSocketSessionManagerService.getSession("sessionId"), excelBytes);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=data.xlsx")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(excelBytes);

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

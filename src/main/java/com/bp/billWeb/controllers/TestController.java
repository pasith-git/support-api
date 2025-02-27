package com.bp.billWeb.controllers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
    private MenuService menuService;

    @Autowired
    private FileIOService fileIOService;

    @GetMapping("/excel2")
    @WithAuthentication
    public ResponseEntity<Object> getExcel2(HttpServletRequest request, HttpServletResponse response)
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

            List<Map<String, Object>> result = this.menuService.getAll(List.of(), Optional.of(List.of()),
                    Optional.of(List.of()), QueryMode.ALL);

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

            this.fileIOService.readExcelFile(
                    "C:\\Users\\Administrator\\Desktop\\rainny_workspace\\static\\zip-files");

            return ResponseEntity.ok()
                    /*
                     * .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=data.xlsx")
                     * .contentType(MediaType.APPLICATION_OCTET_STREAM)
                     */
                    .body("test");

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

            List<Map<String, Object>> result = this.menuService.getAll(List.of(), Optional.of(List.of()),
                    Optional.of(List.of()), QueryMode.ALL);

            /*
             * this.fileIOService.saveExcelFile(result,
             * "C:\\Users\\Administrator\\Desktop\\rainny_workspace\\static\\excel",
             * "test.xlsx");
             */
            WebSocketSession session = webSocketSessionManagerService.getSession("sessionId");

            if (session != null) {
                session.getAttributes().put("sessionId", activeSession.getUserId());
            }

            /*
             * byte[] excelBytes = excelService.generateExcel(data);
             * this.customTextWebSocketHandler
             * .sendBinaryMessageToUser(webSocketSessionManagerService.getSession(
             * "sessionId"), excelBytes);
             */

            /*
             * this.fileIOService
             * .readExcelFile(
             * Paths.get(
             * "C:\\Users\\Administrator\\Desktop\\rainny_workspace\\static\\excel").
             * toString());
             * 
             * this.fileIOService.zipDirectory(
             * "C:\\Users\\Administrator\\Desktop\\rainny_workspace\\static\\excel",
             * "C:\\Users\\Administrator\\Desktop\\rainny_workspace\\static\\zip-files",
             * "test.zip");
             */

            /*
             * this.fileIOService
             * .extractZip(new File(
             * "C:\\Users\\Administrator\\Desktop\\rainny_workspace\\static\\zip-files\\test.zip"
             * ));
             */

            int BATCH_SIZE = 10000;
            int MAX_ROWS = 999999;
            int offset = 0;
            int totalFetchedRows = 0;
            int index = 0;

            String query = "SELECT JSON_OBJECT('transID', itr.trxno, 'Date', itr.txtime, 'Phone_no', itr.cusid, 'Amount', itr.txamt, 'Type', itr.custype, 'Provider', itr.pvdid) FROM inx_trx_req itr LIMIT ? OFFSET ?";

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
                        }

                        totalFetchedRows += rowCount;

                        this.fileIOService.saveExcelFile(batchSizeData,
                                "C:\\Users\\Administrator\\Desktop\\rainny_workspace\\static\\excel",
                                String.format("%s.xlsx", index + 1));

                        index++;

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

            return ResponseEntity.ok()
                    /*
                     * .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=data.xlsx")
                     * .contentType(MediaType.APPLICATION_OCTET_STREAM)
                     */
                    .body("test");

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
                            "SELECT JSON_OBJECT('transID', itr.trxno, 'Date', itr.txtime, 'Phone_no', itr.cusid, 'Amount', itr.txamt, 'Type', itr.custype, 'Provider', itr.pvdid) FROM inx_trx_req itr LIMIT 10000");) {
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
            this.customTextWebSocketHandler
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

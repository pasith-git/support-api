package com.bp.billWeb.services;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import org.apache.commons.compress.utils.CountingOutputStream;
import org.apache.commons.io.FileUtils;
import org.apache.poi.ss.formula.functions.T;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.bp.billWeb.exceptions.HttpException;
import com.bp.billWeb.models.PartnerMappedColumn;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;

@Service
public class FileIOService {

    @Autowired
    private ObjectMapper objectMapper;

    public void zipDirectory(String sourceDir, String destinationDir, String zipFileName) throws Exception {
        Path sourcePath = Paths.get(sourceDir);
        Path destinationPath = Paths.get(destinationDir, zipFileName);
        if (!Files.exists(sourcePath) || !Files.isDirectory(sourcePath)) {
            throw new IllegalArgumentException("Source directory does not exist: " + sourceDir);
        }

        Files.createDirectories(Paths.get(destinationDir));

        try (FileOutputStream fos = new FileOutputStream(destinationPath.toFile());
                ZipOutputStream zipOut = new ZipOutputStream(fos)) {

            Files.walk(sourcePath)
                    .filter(path -> !Files.isDirectory(path))
                    .forEach(path -> {
                        ZipEntry zipEntry = new ZipEntry(sourcePath.relativize(path).toString());
                        try (FileInputStream fis = new FileInputStream(path.toFile())) {
                            zipOut.putNextEntry(zipEntry);
                            byte[] buffer = new byte[1024];
                            int len;
                            while ((len = fis.read(buffer)) > 0) {
                                zipOut.write(buffer, 0, len);
                            }
                            zipOut.closeEntry();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    });
        }
        System.out.println("ZIP file created: " + destinationPath);
    }

    public File[] readZipFile(String directory) throws Exception {
        List<List<Object>> data = new ArrayList<>();
        File folder = new File(directory);
        File[] zipFiles = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".zip"));

        return zipFiles;
    }

    /*
     * public File[] detectAn(MultipartFile file) throws Exception {
     * String extension =
     * file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(
     * ".") + 1)
     * .toLowerCase();
     * 
     * List<String> allowedExtensions = Arrays.asList("xlsx", "xls", "csv");
     * 
     * if (!allowedExtensions.contains(extension)) {
     * throw new HttpException("The given file extension is not allowed",
     * HttpStatus.BAD_REQUEST);
     * }
     * 
     * return;
     * 
     * }
     */

    public File[] getFolders(String directory) throws Exception {
        File folder = new File(directory);
        return folder.listFiles(File::isDirectory);
    }

    public File[] readExcelFiles(String directory) throws Exception {
        File folder = new File(directory);
        File[] excelFiles = folder
                .listFiles((dir, name) -> name.toLowerCase().endsWith(".xlsx") || name.toLowerCase().endsWith(".xls")
                        || name.toLowerCase().endsWith(".csv"));

        return excelFiles;

    }

    public void extractAll(String sourceDir, String destinationDir) throws Exception {
        try (Stream<Path> paths = Files.walk(Paths.get(sourceDir))) {
            paths.filter(Files::isRegularFile)
                    .forEach(path -> {
                        if (path.toString().endsWith(".zip") || path.toString().endsWith(".rar")) {
                            try {
                                extractZip(path.toFile(), destinationDir);
                                path.toFile().delete();
                            } catch (Exception e) {
                                ;
                            }
                        }

                        if (path.toString().endsWith(".xlsx") || path.toString().endsWith(".xls")
                                || path.toString().endsWith(".csv")) {
                            try {
                                try {
                                    Files.createDirectories(Paths.get(destinationDir));
                                } catch (Exception e) {
                                    ;
                                }
                                Files.move(path, Paths.get(destinationDir, path.getFileName().toString()),
                                        StandardCopyOption.REPLACE_EXISTING);
                            } catch (Exception e) {
                                System.out.println(e);
                                ;
                            }
                        }

                    });
        } catch (Exception e) {
            throw e;
        }
    }

    public List<File> extractZip(File zipFile, String destinationDir) throws Exception {
        List<File> extractedFiles = new ArrayList<>();
        Path outputDir = Paths.get(destinationDir);

        if (!Files.exists(outputDir)) {
            Files.createDirectories(outputDir);
        }

        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (!entry.isDirectory()) {
                    File extractedFile = new File(outputDir.toString(), entry.getName());
                    try (FileOutputStream fos = new FileOutputStream(extractedFile)) {
                        byte[] buffer = new byte[1024];
                        int len;
                        while ((len = zis.read(buffer)) > 0) {
                            fos.write(buffer, 0, len);
                        }
                    }
                    extractedFiles.add(extractedFile);

                }
            }
        }
        return extractedFiles;
    }

    public void insertBatch(Connection connection, String tableName, List<String> columnNames,
            List<List<Map<String, Object>>> dataList) {
        if (dataList.isEmpty())
            return;

        String columns = String.join(", ", columnNames);
        String placeholders = columnNames.stream().map(col -> "?").collect(Collectors.joining(", "));
        String sql = "INSERT INTO " + tableName + " (" + columns + ") VALUES (" + placeholders + ")";

        try (
                PreparedStatement ps = connection.prepareStatement(sql)) {
            for (List<Map<String, Object>> rowData : dataList) {
                int batchSize = 1000;
                int count = 0;
                for (int i = 0; i < rowData.size(); i++) {
                    Map<?, ?> rowResult = (Map<?, ?>) rowData.get(i);
                    for (int j = 0; j < columnNames.size(); j++) {
                        ps.setObject(j + 1, rowResult.get(columnNames.get(j)));
                    }
                    ps.addBatch();

                    if (++count % batchSize == 0) {
                        ps.executeBatch();
                    }

                }

                if (count % batchSize != 0) {
                    ps.executeBatch();
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Map<String, Object>> getRowFromExcelFile(String excelFile,
            Map<String, List<PartnerMappedColumn>> mappingColumns) {
        List<Map<String, Object>> data = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        try (FileInputStream fis = new FileInputStream(excelFile);
                Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            Row headerRow = sheet.getRow(0);
            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) {
                headers.add(cell.getStringCellValue().toLowerCase());
            }

            for (Row row : sheet) {
                Map<String, Object> item = new HashMap<>();
                Map<String, Object> description = new HashMap<>();

                if (row.getRowNum() == 0)
                    continue;
                for (int i = 0; i < headers.size(); i++) {
                    String key = headers.get(i).toLowerCase();
                    PartnerMappedColumn partnerMappedColumn = mappingColumns.get(key).get(0);
                    Object value = getCellValue(row.getCell(i));
                    if (row.getCell(i).getCellType() == CellType.STRING) {
                        value = parseValues(mappingColumns.get(key), value, description);
                    }

                    if (!key.equals(partnerMappedColumn.getMappedColumnName())) {
                        description.put("column_mapping",
                                String.format("%s -> %s", key, partnerMappedColumn.getMappedColumnName()));
                    }

                    item.put(partnerMappedColumn.getMappedColumnName(), value);
                    if (description.size() > 0) {
                        item.put("description", this.objectMapper.writeValueAsString(description));
                    }
                    item.put("file_name", Paths.get(excelFile).getFileName().toString());
                    item.put("created_at", now);
                    item.put("updated_at", now);
                }
                /*
                 * item.put("svrcat", "01");
                 * item.put("res_code", "00");
                 * item.put("res_des", "Transaction successfully");
                 */

                data.add(item);

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return data;
    }

    public List<Map<String, Object>> getRowFromCSVFile(String csvFile,
            Map<String, List<PartnerMappedColumn>> mappingColumns) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String headerLine = br.readLine();
            if (headerLine == null)
                return resultList;

            String[] headers = headerLine.split(",");

            String line;
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                Map<String, Object> rowMap = new HashMap<>();

                Map<String, Object> description = new HashMap<>();

                for (int i = 0; i < headers.length; i++) {
                    String key = headers[i].trim().toLowerCase();
                    PartnerMappedColumn partnerMappedColumn = mappingColumns.get(key).get(0);
                    String value = values.length > 0 ? values[i].trim() : "";
                    if (!value.isBlank()) {
                        value = (String) parseValues(mappingColumns.get(key), value, description);
                        if (mappingColumns.containsKey(key)) {

                            if (!key.equals(partnerMappedColumn.getMappedColumnName())) {
                                description.put(
                                        String.format("column_name_mapping_%s",
                                                partnerMappedColumn.getMappedColumnName()),
                                        String.format("%s -> %s", key, partnerMappedColumn.getMappedColumnName()));
                            }

                            rowMap.put(partnerMappedColumn.getMappedColumnName(), parseValue(value));
                            rowMap.put("file_name", Paths.get(csvFile).getFileName().toString());
                            rowMap.put("created_at", now);
                            rowMap.put("updated_at", now);
                        }
                    }

                }

                rowMap.put("description", this.objectMapper.writeValueAsString(description));

                if (rowMap.size() > 0) {
                    resultList.add(rowMap);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return resultList;
    }

    public Object parseValues(List<PartnerMappedColumn> columns, Object value, Map<String, Object> description) {
        for (PartnerMappedColumn partnerMappedColumn : columns) {
            try {
                if (partnerMappedColumn.getColumnFormatType() != null) {
                    if (partnerMappedColumn.getColumnFormatType().toLowerCase().equals("date")) {
                        DateTimeFormatter inputFormatter = DateTimeFormatter
                                .ofPattern(partnerMappedColumn.getColumnFormatValue());
                        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

                        LocalDateTime dateTime = LocalDateTime.parse((String) value, inputFormatter);

                        value = dateTime.format(outputFormatter);
                        description.put(
                                String.format("column_format_value_mapping_%s",
                                        partnerMappedColumn.getMappedColumnName()),
                                String.format("%s -> yyyy-MM-dd HH:mm:ss successful",
                                        partnerMappedColumn.getColumnFormatValue()));
                        break;
                    }
                }
            } catch (Exception e) {
                if (partnerMappedColumn.getColumnFormatType() != null) {
                    if (partnerMappedColumn.getColumnFormatType().toLowerCase().equals("date")) {
                        description.put(String.format("column_format_value_mapping_%s",
                                partnerMappedColumn.getMappedColumnName()),
                                String.format("%s -> yyyy-MM-dd HH:mm:ss failed",
                                        partnerMappedColumn.getColumnFormatValue()));
                    }
                }
            }

        }
        return value;
    }

    public byte[] writeExcelByteArray(Workbook workbook)
            throws Exception {
        try {

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            return outputStream.toByteArray();

        } finally {
            if (workbook != null) {
                workbook.close();
            }
        }
    }

    public Long saveExcelFile(List<Map<String, Object>> dataList, String directory, String fileName)
            throws Exception {
        Workbook workbook = null;
        try {
            workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Data");

            if (dataList == null || dataList.isEmpty()) {
                throw new IllegalArgumentException("Data list cannot be null or empty.");
            }

            Row headerRow = sheet.createRow(0);
            Map<String, Object> firstMap = dataList.get(0);
            int cellIndex = 0;

            for (String header : firstMap.keySet()) {
                headerRow.createCell(cellIndex++).setCellValue(header);
            }

            int rowNum = 1;
            for (Map<String, Object> dataMap : dataList) {
                Row row = sheet.createRow(rowNum++);

                cellIndex = 0;
                for (Map.Entry<String, Object> entry : firstMap.entrySet()) {
                    Cell cell = row.createCell(cellIndex++);
                    Object value = dataMap.get(entry.getKey());
                    setCellValueDynamically(cell, value);
                }
            }
            for (int i = 0; i < firstMap.size(); i++) {
                sheet.autoSizeColumn(i);
            }

            File dir = new File(directory);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                if (created) {
                    System.out.println("Directory created successfully.");
                } else {
                    System.out.println("Directory already exists or failed to create.");
                }
            }

            String filePath = directory + File.separator + fileName;

            long byteWritten = 0L;

            ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
            workbook.write(byteOut);
            byteWritten = byteOut.size();

            FileOutputStream fileOut = new FileOutputStream(filePath);
            byteOut.writeTo(fileOut);

            fileOut.close();
            workbook.close();
            byteOut.close();

            return byteWritten;
        } finally {
            if (workbook != null) {
                workbook.close();
            }
        }
    }

    public int getExcelSize(List<Map<String, Object>> dataList, String directory, String fileName)
            throws Exception {
        Workbook workbook = null;
        try {
            workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Data");

            if (dataList == null || dataList.isEmpty()) {
                throw new IllegalArgumentException("Data list cannot be null or empty.");
            }

            Row headerRow = sheet.createRow(0);
            Map<String, Object> firstMap = dataList.get(0);
            int cellIndex = 0;

            for (String header : firstMap.keySet()) {
                headerRow.createCell(cellIndex++).setCellValue(header);
            }

            int rowNum = 1;
            for (Map<String, Object> dataMap : dataList) {
                Row row = sheet.createRow(rowNum++);

                cellIndex = 0;
                for (Map.Entry<String, Object> entry : firstMap.entrySet()) {
                    Cell cell = row.createCell(cellIndex++);
                    Object value = dataMap.get(entry.getKey());
                    setCellValueDynamically(cell, value);
                }
            }
            for (int i = 0; i < firstMap.size(); i++) {
                sheet.autoSizeColumn(i);
            }

            File dir = new File(directory);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                if (created) {
                    System.out.println("Directory created successfully.");
                } else {
                    System.out.println("Directory already exists or failed to create.");
                }
            }

            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            workbook.write(byteArrayOutputStream);

            byte[] byteArray = byteArrayOutputStream.toByteArray();

            return byteArray.length;
        } finally {
            if (workbook != null) {
                workbook.close();
            }
        }
    }

    public void setCellValueDynamically(Cell cell, Object value) {
        if (value == null) {
            cell.setCellValue("");
        } else if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else if (value instanceof Boolean) {
            cell.setCellValue((Boolean) value);
        } else {
            cell.setCellValue(value.toString());
        }
    }

    private Object parseValue(String value) {
        if (value.matches("-?\\d+"))
            return Integer.parseInt(value);
        if (value.matches("-?\\d+\\.\\d+"))
            return Double.parseDouble(value);
        return value;
    }

    private Object getCellValue(Cell cell) {
        if (cell == null)
            return null;
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue();
                } else {
                    return cell.getNumericCellValue();
                }
            case BOOLEAN:
                return cell.getBooleanCellValue();
            case FORMULA:
                return cell.getCellFormula();
            default:
                return null;
        }

    }
}
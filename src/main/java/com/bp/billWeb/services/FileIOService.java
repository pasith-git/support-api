package com.bp.billWeb.services;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class FileIOService {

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

    public void readExcelFile(String directory) throws Exception {
        File folder = new File(directory);
        File[] zipFiles = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".zip"));

        if (zipFiles == null)
            return;

        for (File zipFile : zipFiles) {
            List<File> extractedFiles = extractZip(zipFile);
            for (File file : extractedFiles) {
                if (file.getName().endsWith(".xlsx") || file.getName().endsWith(".xls")) {
                    readExcelAndInsertIntoDatabase(file);
                }
            }
        }

    }

    public void extractAllZips(String sourceDir) throws Exception {
        try (Stream<Path> paths = Files.walk(Paths.get(sourceDir))) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".zip"))
                    .forEach(path -> {
                        try {
                            extractZip(path.toFile());
                        } catch (Exception e) {
                            ;
                        }
                    });
        } catch (Exception e) {
            throw e;
        }
    }

    public List<File> extractZip(File zipFile) throws Exception {
        List<File> extractedFiles = new ArrayList<>();
        Path outputDir = Paths.get(zipFile.getParent());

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

    private void readExcelAndInsertIntoDatabase(File excelFile) {
        try (FileInputStream fis = new FileInputStream(excelFile);
                Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                if (row.getRowNum() == 0)
                    continue;
                for (Cell cell : row) {
                    Object value = getCellValue(cell);

                    System.out.println("Row " + row.getRowNum() + ", Column " + cell.getColumnIndex() + ": " + value);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String saveExcelFile(List<Map<String, Object>> dataList, String directory, String fileName)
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

            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }

            return filePath;
        } finally {
            if (workbook != null) {
                workbook.close();
            }
        }
    }

    private static void setCellValueDynamically(Cell cell, Object value) {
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

    private Object getCellValue(Cell cell) {
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue(); // Return the date as an Object
                } else {
                    return cell.getNumericCellValue(); // Return the numeric value as an Object
                }
            case BOOLEAN:
                return cell.getBooleanCellValue(); // Return boolean as Object
            case FORMULA:
                return cell.getCellFormula(); // Return formula as a string
            default:
                return null;
        }
    }
}

package com.bp.api.services;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class ExcelService {

    public byte[] generateExcel(List<Map<String, Object>> data) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Data");

        if (data.isEmpty()) {
            throw new IllegalArgumentException("Data list is empty.");
        }

        long totalRows = sheet.getPhysicalNumberOfRows();
        long rowsProcessed = 0;

        Set<String> headers = data.get(0).keySet();
        int rowIdx = 0;

        Row headerRow = sheet.createRow(rowIdx++);
        int colIdx = 0;
        for (String header : headers) {
            Cell cell = headerRow.createCell(colIdx++);
            cell.setCellValue(header);
            cell.setCellStyle(getHeaderCellStyle(workbook));
        }

        for (Map<String, Object> rowMap : data) {
            Row row = sheet.createRow(rowIdx++);
            colIdx = 0;
            for (String header : headers) {
                Cell cell = row.createCell(colIdx++);
                Object value = rowMap.get(header);
                setCellValue(cell, value);
            }
        }

        for (int i = 0; i < headers.size(); i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        return outputStream.toByteArray();
    }

    private void setCellValue(Cell cell, Object value) {
        if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else if (value instanceof Boolean) {
            cell.setCellValue((Boolean) value);
        } else {
            cell.setCellValue(value != null ? value.toString() : "");
        }
        
    }

    private CellStyle getHeaderCellStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }
}

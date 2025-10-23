package com.example.tes.service;
import com.example.tes.entity.Detail;
import com.example.tes.entity.Header;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@Service
@Slf4j
public class ExcelService {
    
    public List<Header> readExcelFile(File excelFile) throws Exception {
        log.info("Reading Excel file: {}", excelFile.getName());
        
        try (FileInputStream fis = new FileInputStream(excelFile);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet headerSheet = workbook.getSheet("HEADER");
            Sheet detailSheet = workbook.getSheet("DETAIL");
            
            if (headerSheet == null || detailSheet == null) {
                throw new IllegalArgumentException("Excel must contain HEADER and DETAIL sheets");
            }
            
            Map<String, Header> headerMap = readHeaderSheet(headerSheet);
            readDetailSheet(detailSheet, headerMap);
            
            return new ArrayList<>(headerMap.values());
        }
    }
    
    private Map<String, Header> readHeaderSheet(Sheet sheet) {
        Map<String, Header> headerMap = new HashMap<>();
        
        // Skip header row (row 0)
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            
            Header header = new Header();
            header.setPoNumber(getCellValueAsString(row.getCell(0)));
            header.setPoDate(getCellValueAsDate(row.getCell(1)));
            header.setBuyerName(getCellValueAsString(row.getCell(2)));
            header.setBuyerAddr(getCellValueAsString(row.getCell(3)));
            
            headerMap.put(header.getPoNumber(), header);
            log.debug("Read header: {}", header.getPoNumber());
        }
        
        return headerMap;
    }
    
    private void readDetailSheet(Sheet sheet, Map<String, Header> headerMap) {
        // Skip header row (row 0)
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            
            Detail detail = new Detail();
            String poNumber = getCellValueAsString(row.getCell(0));
            detail.setPartNo(getCellValueAsString(row.getCell(1)));
            detail.setPartName(getCellValueAsString(row.getCell(2)));
            detail.setQty(getCellValueAsInteger(row.getCell(3)));
            detail.setUnit(getCellValueAsString(row.getCell(4)));
            detail.setPrice(getCellValueAsDouble(row.getCell(5)));
            
            Header header = headerMap.get(poNumber);
            if (header != null) {
                header.addDetail(detail);
                log.debug("Read detail for PO {}: {}", poNumber, detail.getPartNo());
            }
        }
    }
    
    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }
    
    private LocalDate getCellValueAsDate(Cell cell) {
        if (cell == null) return null;
        
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getDateCellValue().toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
        }
        
        return null;
    }
    
    private Integer getCellValueAsInteger(Cell cell) {
        if (cell == null) return 0;
        
        if (cell.getCellType() == CellType.NUMERIC) {
            return (int) cell.getNumericCellValue();
        }
        
        return 0;
    }
    
    private Double getCellValueAsDouble(Cell cell) {
        if (cell == null) return 0.0;
        
        if (cell.getCellType() == CellType.NUMERIC) {
            return cell.getNumericCellValue();
        }
        
        return 0.0;
    }
}
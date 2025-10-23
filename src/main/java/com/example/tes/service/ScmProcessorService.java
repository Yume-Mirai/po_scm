package com.example.tes.service;

import com.example.tes.entity.Header;
import com.example.tes.repository.HeaderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScmProcessorService {
    
    private final ExcelService excelService;
    private final XmlService xmlService;
    private final HeaderRepository headerRepository;
    
    @Value("${app.folder.inbox}")
    private String inboxPath;
    
    @Value("${app.folder.outbox}")
    private String outboxPath;
    
    @Transactional
    public void processExcelFiles() {
        log.info("Starting Excel file processing...");
        
        File inboxFolder = new File(inboxPath);
        
        if (!inboxFolder.exists() || !inboxFolder.isDirectory()) {
            log.error("INBOX folder not found: {}", inboxPath);
            return;
        }
        
        File[] excelFiles = inboxFolder.listFiles((dir, name) -> 
            name.toLowerCase().endsWith(".xlsx") || name.toLowerCase().endsWith(".xls"));
        
        if (excelFiles == null || excelFiles.length == 0) {
            log.info("No Excel files found in INBOX folder");
            return;
        }
        
        log.info("Found {} Excel file(s) to process", excelFiles.length);
        
        for (File excelFile : excelFiles) {
            try {
                processFile(excelFile);
            } catch (Exception e) {
                log.error("Error processing file: {}", excelFile.getName(), e);
            }
        }
        
        log.info("Excel file processing completed");
    }
    
    private void processFile(File excelFile) throws Exception {
        log.info("Processing file: {}", excelFile.getName());
        
        // Step 1: Read Excel file
        List<Header> headers = excelService.readExcelFile(excelFile);
        log.info("Read {} header(s) from Excel", headers.size());
        
        // Step 2: Save to database
        for (Header header : headers) {
            headerRepository.save(header);
            log.info("Saved header to database: {}", header.getPoNumber());
        }
        
        // Step 3: Generate XML files
        File outboxFolder = new File(outboxPath);
        if (!outboxFolder.exists()) {
            outboxFolder.mkdirs();
        }
        
        for (Header header : headers) {
            xmlService.generateXmlFile(header, outboxPath);
            log.info("Generated XML for: {}", header.getPoNumber());
        }
        
        log.info("File processed successfully: {}", excelFile.getName());
    }
    
    public void displayDataFromDatabase() {
        log.info("=== DATA FROM DATABASE ===");
        
        List<Header> headers = headerRepository.findAll();
        
        if (headers.isEmpty()) {
            log.info("No data found in database");
            return;
        }
        
        for (Header header : headers) {
            log.info("PO Number: {}", header.getPoNumber());
            log.info("PO Date: {}", header.getPoDate());
            log.info("Buyer Name: {}", header.getBuyerName());
            log.info("Buyer Address: {}", header.getBuyerAddr());
            log.info("Details:");
            
            for (var detail : header.getDetails()) {
                log.info("  - Part: {} | Name: {} | Qty: {} {} | Price: {}", 
                    detail.getPartNo(), 
                    detail.getPartName(), 
                    detail.getQty(), 
                    detail.getUnit(), 
                    detail.getPrice());
            }
            log.info("---");
        }
    }
}
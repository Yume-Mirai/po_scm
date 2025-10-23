package com.example.tes.service;

import com.example.tes.entity.Detail;
import com.example.tes.entity.Header;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class XmlService {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public void generateXmlFile(Header header, String outputPath) throws Exception {
        log.info("Generating XML for PO: {}", header.getPoNumber());
        
        File xmlFile = new File(outputPath, header.getPoNumber() + ".xml");
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(xmlFile))) {
            writer.println("<?xml version=\"1.0\" encoding=\"utf-8\"?>");
            writer.println("<HEADERS>");
            writer.println("  <HEADER>");
            
            // Write header information
            writer.println("    <PO_NUMBER>" + header.getPoNumber() + "</PO_NUMBER>");
            writer.println("    <PO_DATE>" + header.getPoDate().format(DATE_FORMATTER) + "</PO_DATE>");
            writer.println("    <BUYER_NAME>" + escapeXml(header.getBuyerName()) + "</BUYER_NAME>");
            writer.println("    <BUYER_ADDR>" + escapeXml(header.getBuyerAddr()) + "</BUYER_ADDR>");
            
            // Write details
            writer.println("    <DETAILS>");
            
            for (Detail detail : header.getDetails()) {
                writer.println("      <DETAIL>");
                writer.println("        <PART_NO>" + escapeXml(detail.getPartNo()) + "</PART_NO>");
                writer.println("        <PART_NAME>" + escapeXml(detail.getPartName()) + "</PART_NAME>");
                writer.println("        <QTY>" + detail.getQty() + "</QTY>");
                writer.println("        <UNIT>" + escapeXml(detail.getUnit()) + "</UNIT>");
                writer.println("        <PRICE>" + detail.getPrice().longValue() + "</PRICE>");
                writer.println("      </DETAIL>");
            }
            
            writer.println("    </DETAILS>");
            writer.println("  </HEADER>");
            writer.println("</HEADERS>");
        }
        
        log.info("XML file generated: {}", xmlFile.getAbsolutePath());
    }
    
    private String escapeXml(String value) {
        if (value == null) return "";
        
        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&apos;");
    }
}
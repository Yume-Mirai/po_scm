package com.example.tes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.example.tes.service.ScmProcessorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;

@SpringBootApplication
@RequiredArgsConstructor
@Slf4j
public class TesApplication implements CommandLineRunner {

    private final ScmProcessorService scmProcessorService;

    public static void main(String[] args) {
        SpringApplication.run(TesApplication.class, args);
    }

    @Override
    public void run(String... args) {
        log.info("===========================================");
        log.info("SCM Processor Application Started");
        log.info("===========================================");

        try {
            // Process Excel files from INBOX
            scmProcessorService.processExcelFiles();

            // Display data from database
            scmProcessorService.displayDataFromDatabase();

            log.info("===========================================");
            log.info("Application completed successfully");
            log.info("===========================================");

        } catch (Exception e) {
            log.error("Application error", e);
        }
    }
}


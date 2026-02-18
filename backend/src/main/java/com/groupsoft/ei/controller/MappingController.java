package com.groupsoft.ei.controller;

import com.groupsoft.ei.service.ExcelProcessingService;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MappingController {

    private final ExcelProcessingService excelProcessingService;
    private final DataSource dataSource;

    public MappingController(@Lazy ExcelProcessingService excelProcessingService, DataSource dataSource) {
        this.excelProcessingService = excelProcessingService;
        this.dataSource = dataSource;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        try (Connection connection = dataSource.getConnection()) {
            if (connection.isValid(1)) {
                response.put("database", "connected");
            } else {
                response.put("database", "disconnected");
            }
        } catch (SQLException e) {
            response.put("database", "disconnected");
            response.put("error", e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping("/transform")
    public ResponseEntity<?> transformExcelFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Please upload a file.");
        }

        try {
            List<Map<String, String>> transformedData = excelProcessingService.transformToSapFormat(file);
            return ResponseEntity.ok(transformedData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing file: " + e.getMessage());
        }
    }
}
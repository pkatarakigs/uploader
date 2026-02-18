package com.groupsoft.ei.service;

import org.apache.poi.ss.usermodel.*;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@Service
public class ExcelProcessingService {

    private final EnterpriseAiService aiService;

    public ExcelProcessingService(@Lazy EnterpriseAiService aiService) {
        this.aiService = aiService;
    }

    public List<Map<String, String>> transformToSapFormat(MultipartFile file) throws Exception {
        Workbook workbook = WorkbookFactory.create(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);
        Row headerRow = sheet.getRow(0);

        // Use DataFormatter to safely read cell values as strings, regardless of cell type.
        DataFormatter dataFormatter = new DataFormatter();

        // 1. Map columns using AI
        Map<Integer, String> colMap = new HashMap<>();
        for (Cell cell : headerRow) {
            String headerText = dataFormatter.formatCellValue(cell).trim();
            if (!headerText.isEmpty()) {
                colMap.put(cell.getColumnIndex(), aiService.resolveAndTrain(headerText));
            }
        }

        // 2. Unpivot logic
        List<Map<String, String>> sapData = new ArrayList<>();
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue; // Skip empty rows

            // Standard: Col 0 is primary ID
            String objectId = dataFormatter.formatCellValue(row.getCell(0));
            if (objectId.isEmpty()) continue; // Skip rows without a primary ID

            for (var entry : colMap.entrySet()) {
                if (!entry.getValue().equals("UNMAPPED")) {
                    Map<String, String> verticalRow = new LinkedHashMap<>();
                    verticalRow.put("OBJECT_ID", objectId);
                    verticalRow.put("CHAR_NAME", entry.getValue());
                    
                    // Safely get cell value using DataFormatter
                    Cell valueCell = row.getCell(entry.getKey());
                    verticalRow.put("VALUE", dataFormatter.formatCellValue(valueCell));
                    sapData.add(verticalRow);
                }
            }
        }
        return sapData;
    }
}
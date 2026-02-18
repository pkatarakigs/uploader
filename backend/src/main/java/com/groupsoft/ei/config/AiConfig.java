package com.groupsoft.ei.config;

import com.groupsoft.ei.service.EnterpriseAiService;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    private final EnterpriseAiService aiService;

    public AiConfig(EnterpriseAiService aiService) {
        this.aiService = aiService;
    }

    @PostConstruct
    public void preTrainModel() {
        try {
            System.out.println("Attempting to pre-train AI model with common data points...");

            // Pre-train with common variations to improve cold-start accuracy
            aiService.train("Customer ID", "CUSTOMER_ID");
            aiService.train("Cust. No.", "CUSTOMER_ID");
            aiService.train("Customer Number", "CUSTOMER_ID");
            aiService.train("Product Code", "PRODUCT_CODE");
            aiService.train("Material", "PRODUCT_CODE");
            aiService.train("SKU", "PRODUCT_CODE");
            aiService.train("Quantity", "QUANTITY");
            aiService.train("Qty", "QUANTITY");
            aiService.train("Amount", "QUANTITY");
            aiService.train("Price", "UNIT_PRICE");
            aiService.train("Unit Price", "UNIT_PRICE");
            aiService.train("Cost", "UNIT_PRICE");

            System.out.println("AI model pre-training completed successfully.");
        } catch (Exception e) {
            // Log a warning that pre-training failed, but allow the application to start.
            System.err.println("WARNING: AI model pre-training failed. This may be due to a missing or unavailable database connection. The application will start, but initial mapping accuracy may be reduced. Please check your database configuration and restart.");
        }
    }
}

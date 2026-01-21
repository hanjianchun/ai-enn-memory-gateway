package com.enn.memory.integration.ai.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * External Service Tool
 *
 * Bean that simulates calling external services for tool calling.
 * Methods are registered as FunctionCallbacks by ToolCallingAIService.
 */
@Slf4j
@Component
public class ExternalServiceTool {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String DESCRIPTION = "Simulate calling an external API to fetch data. Returns mock data based on resource type and ID";

    /**
     * Mock external API call - simulates fetching data from an external system
     *
     * @param resourceType Type of resource to fetch (e.g., "user", "product", "order")
     * @param resourceId ID of the resource to fetch
     * @return Mock response data
     */
    public String mockExternalApiCall(String resourceType, String resourceId) {
        log.debug("ExternalServiceTool.mockExternalApiCall(resourceType={}, resourceId={}) called", resourceType, resourceId);

        if (resourceType == null || resourceId == null) {
            return "Error: Both resourceType and resourceId are required";
        }

        String timestamp = LocalDateTime.now().format(FORMATTER);
        String transactionId = UUID.randomUUID().toString().substring(0, 8);

        // Generate mock response based on resource type
        String response;
        switch (resourceType.toLowerCase()) {
            case "user":
                response = String.format(
                        "User Data [ID: %s]\n" +
                        "Name: Mock User\n" +
                        "Email: user%d@example.com\n" +
                        "Status: Active\n" +
                        "Last Login: %s\n" +
                        "Transaction ID: %s",
                        resourceId, Math.abs(resourceId.hashCode()) % 1000, timestamp, transactionId
                );
                break;
            case "product":
                response = String.format(
                        "Product Data [ID: %s]\n" +
                        "Name: Mock Product %d\n" +
                        "Price: $%d.00\n" +
                        "Stock: %d units\n" +
                        "Category: Electronics\n" +
                        "Transaction ID: %s",
                        resourceId, Math.abs(resourceId.hashCode()) % 100, Math.abs(resourceId.hashCode()) % 500 + 50, Math.abs(resourceId.hashCode()) % 100, transactionId
                );
                break;
            case "order":
                response = String.format(
                        "Order Data [ID: %s]\n" +
                        "Customer ID: C%d\n" +
                        "Items: %d products\n" +
                        "Total: $%d.00\n" +
                        "Status: Shipped\n" +
                        "Created: %s\n" +
                        "Transaction ID: %s",
                        resourceId, Math.abs(resourceId.hashCode()) % 500, Math.abs(resourceId.hashCode()) % 5 + 1, Math.abs(resourceId.hashCode()) % 1000 + 100, timestamp, transactionId
                );
                break;
            default:
                response = String.format(
                        "Resource Data [Type: %s, ID: %s]\n" +
                        "Status: Found\n" +
                        "Timestamp: %s\n" +
                        "Transaction ID: %s\n" +
                        "Note: This is mock data for demonstration purposes",
                        resourceType, resourceId, timestamp, transactionId
                );
        }

        log.debug("ExternalServiceTool returning mock response");
        return response;
    }

    /**
     * Mock search in external system
     *
     * @param query Search query string
     * @param limit Maximum number of results (default: 10)
     * @return Mock search results
     */
    public String mockExternalSearch(String query, Integer limit) {
        log.debug("ExternalServiceTool.mockExternalSearch(query={}, limit={}) called", query, limit);

        if (query == null || query.trim().isEmpty()) {
            return "Error: Query string is required";
        }

        int resultLimit = (limit != null && limit > 0) ? Math.min(limit, 50) : 10;
        String timestamp = LocalDateTime.now().format(FORMATTER);

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Search Results for '%s'\n", query));
        sb.append(String.format("Found: %d mock results\n", resultLimit));
        sb.append(String.format("Timestamp: %s\n\n", timestamp));

        for (int i = 1; i <= resultLimit; i++) {
            sb.append(String.format("[%d] Result %d: %s\n", i, i, query + " - Match " + i));
        }

        return sb.toString();
    }

    /**
     * Get mock external API data - helper method for registry discovery
     * Delegates to mockExternalApiCall with default mock values
     *
     * @return Mock external API response
     */
    public String getExternalApiData() {
        return mockExternalApiCall("mock", "123");
    }

    /**
     * Tool description for FunctionCallback registration
     */
    public String getDescription() {
        return DESCRIPTION;
    }

    /**
     * Tool name for FunctionCallback registration
     */
    public String getName() {
        return "externalApi";
    }
}

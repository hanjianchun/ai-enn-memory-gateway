package com.enn.memory.integration.ai.tool;

import com.enn.memory.facade.ai.dto.tool.DateTimeResponse;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * DateTime Tool
 *
 * Bean providing current date and time information for tool calling.
 * Methods are registered as FunctionCallbacks by ToolCallingAIService.
 */
@Slf4j
@Component
public class DateTimeTool {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String DESCRIPTION = "Get the current date and time";

    /**
     * Get the current date and time
     *
     * @return Current date and time as formatted string
     */
    public String getCurrentDateTime() {
        log.debug("DateTimeTool.getCurrentDateTime() called");
        LocalDateTime now = LocalDateTime.now();
        String formatted = now.format(FORMATTER);

        DateTimeResponse response = DateTimeResponse.builder()
                .currentDateTime(formatted)
                .timezone(ZoneId.systemDefault().toString())
                .build();

        log.debug("DateTimeTool returning: {}", response);
        return response.getCurrentDateTime() + " (Timezone: " + response.getTimezone() + ")";
    }

    /**
     * Get current date and time in a specific format
     *
     * @param format Optional date format string (default: yyyy-MM-dd HH:mm:ss)
     * @return Formatted current date/time
     */
    public String getCurrentDateTimeFormatted(String format) {
        log.debug("DateTimeTool.getCurrentDateTimeFormatted(format={}) called", format);

        DateTimeFormatter formatter = FORMATTER;
        if (format != null && !format.trim().isEmpty()) {
            try {
                formatter = DateTimeFormatter.ofPattern(format);
            } catch (IllegalArgumentException e) {
                log.warn("Invalid format '{}', using default format", format);
            }
        }

        return LocalDateTime.now().format(formatter);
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
        return "getCurrentDateTime";
    }
}

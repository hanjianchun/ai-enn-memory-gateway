package com.enn.memory.facade.ai.dto.tool;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DateTime Response
 *
 * Response DTO for DateTime tool returning current date and time
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DateTimeResponse {

    /**
     * Current date and time
     */
    private String currentDateTime;

    /**
     * Timezone information
     */
    private String timezone;
}

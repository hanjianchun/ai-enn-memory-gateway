package com.enn.memory.web.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 更新内存记录请求
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemoryRecordUpdateRequest {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空")
    private Long id;

    /**
     * 内容
     */
    private String content;
}

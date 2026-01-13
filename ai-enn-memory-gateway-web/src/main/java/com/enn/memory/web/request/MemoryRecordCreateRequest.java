package com.enn.memory.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建内存记录请求
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemoryRecordCreateRequest {

    /**
     * 内容
     */
    @NotBlank(message = "内容不能为空")
    @Size(max = 5000, message = "内容长度不能超过5000")
    private String content;

    /**
     * 时间戳
     */
    private java.time.LocalDateTime timestamp;
}

package com.enn.memory.web.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 内存记录响应对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemoryRecordResponse {

    /**
     * 主键 ID
     */
    private Long id;

    /**
     * 内容
     */
    private String content;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

package com.enn.memory.web.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 查询内存记录请求
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemoryRecordQueryRequest {

    /**
     * 页码（从1开始）
     */
    private Integer pageNum = 1;

    /**
     * 每页大小
     */
    private Integer pageSize = 10;
}

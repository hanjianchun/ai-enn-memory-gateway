package com.enn.memory.biz.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 内存记录数据传输对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemoryRecordDTO {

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

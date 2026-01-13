package com.enn.memory.biz.service;

import com.enn.memory.facade.dto.MemoryRecordDTO;
import com.enn.memory.common.result.PageResponse;

/**
 * 内存记录服务接口
 *
 * <p>This is the internal service interface for biz-service implementation.
 * For the shared facade interface used by integration layer, see:
 * {@link com.enn.memory.facade.service.MemoryRecordService}
 */
public interface MemoryRecordService {

    /**
     * 创建内存记录
     *
     * @param content 内容
     * @param timestamp 时间戳
     * @return 创建后的内存记录 DTO
     */
    MemoryRecordDTO create(String content, java.time.LocalDateTime timestamp);

    /**
     * 根据 ID 查询记录
     *
     * @param id 记录 ID
     * @return 内存记录 DTO
     * @throws com.enn.memory.common.exception.DataNotFoundException 记录不存在
     */
    MemoryRecordDTO getById(Long id);

    /**
     * 更新记录
     *
     * @param id 记录 ID
     * @param content 内容
     * @return 更新后的内存记录 DTO
     * @throws com.enn.memory.common.exception.DataNotFoundException 记录不存在
     */
    MemoryRecordDTO update(Long id, String content);

    /**
     * 删除记录
     *
     * @param id 记录 ID
     * @return 删除的记录数（0 或 1）
     */
    int deleteById(Long id);

    /**
     * 分页查询记录
     *
     * @param pageNum 页码（从1开始）
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResponse<MemoryRecordDTO> list(Integer pageNum, Integer pageSize);
}

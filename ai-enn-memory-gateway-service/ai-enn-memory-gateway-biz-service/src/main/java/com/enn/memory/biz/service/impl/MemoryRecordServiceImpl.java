package com.enn.memory.biz.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.enn.memory.biz.service.MemoryRecordService;
import com.enn.memory.facade.dto.MemoryRecordDTO;
import com.enn.memory.common.exception.DataAccessException;
import com.enn.memory.common.exception.DataNotFoundException;
import com.enn.memory.common.result.PageResponse;
import com.enn.memory.dal.mapper.MemoryRecordMapper;
import com.enn.memory.dal.po.MemoryRecordPO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 内存记录服务实现
 * 继承 ServiceImpl 获取 MyBatis-Plus 基础 CRUD 能力
 * 实现内部 biz-service 接口和共享的 facade 接口
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class MemoryRecordServiceImpl
        extends ServiceImpl<MemoryRecordMapper, MemoryRecordPO>
        implements MemoryRecordService, com.enn.memory.facade.service.MemoryRecordService {

    @Override
    public MemoryRecordDTO create(String content, LocalDateTime timestamp) {
        log.info("创建内存记录, content={}", content);
        try {
            LocalDateTime now = timestamp != null ? timestamp : LocalDateTime.now();
            MemoryRecordPO po = MemoryRecordPO.builder()
                    .content(content)
                    .createTime(now)
                    .updateTime(now)
                    .build();
            save(po);  // 使用 MyBatis-Plus IService 方法
            log.info("创建内存记录成功, id={}", po.getId());
            return toDTO(po);
        } catch (Exception e) {
            log.error("创建内存记录失败", e);
            throw new DataAccessException("创建内存记录失败", e);
        }
    }

    @Override
    public MemoryRecordDTO getById(Long id) {
        log.info("查询内存记录, id={}", id);
        MemoryRecordPO po = super.getById(id);  // 使用 MyBatis-Plus IService 方法
        if (po == null) {
            log.warn("内存记录不存在, id={}", id);
            throw new DataNotFoundException("内存记录不存在，ID: " + id);
        }
        return toDTO(po);
    }

    @Override
    public MemoryRecordDTO update(Long id, String content) {
        log.info("更新内存记录, id={}, content={}", id, content);
        try {
            // 先查询是否存在
            getById(id);

            MemoryRecordPO po = MemoryRecordPO.builder()
                    .id(id)
                    .content(content)
                    .build();

            boolean success = updateById(po);  // 使用 MyBatis-Plus IService 方法
            if (!success) {
                throw new DataNotFoundException("更新失败，内存记录不存在，ID: " + id);
            }

            log.info("更新内存记录成功, id={}", id);
            // 重新查询完整记录
            return getById(id);
        } catch (DataNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("更新内存记录失败", e);
            throw new DataAccessException("更新内存记录失败", e);
        }
    }

    @Override
    public int deleteById(Long id) {
        log.info("删除内存记录, id={}", id);
        try {
            boolean success = removeById(id);  // 使用 MyBatis-Plus IService 方法
            log.info("删除内存记录完成, id={}, success={}", id, success);
            return success ? 1 : 0;
        } catch (Exception e) {
            log.error("删除内存记录失败", e);
            throw new DataAccessException("删除内存记录失败", e);
        }
    }

    @Override
    public PageResponse<MemoryRecordDTO> list(Integer pageNum, Integer pageSize) {
        log.info("查询内存记录列表, pageNum={}, pageSize={}", pageNum, pageSize);
        try {
            // 使用 MyBatis-Plus IService 分页方法
            Page<MemoryRecordPO> page = page(
                    new Page<>(pageNum, pageSize),
                    null  // 不需要自定义查询条件
            );

            return PageResponse.<MemoryRecordDTO>builder()
                    .list(page.getRecords().stream().map(this::toDTO).toList())
                    .total(page.getTotal())
                    .pageNum(pageNum)
                    .pageSize(pageSize)
                    .build();
        } catch (Exception e) {
            log.error("查询内存记录列表失败", e);
            throw new DataAccessException("查询内存记录列表失败", e);
        }
    }

    private MemoryRecordDTO toDTO(MemoryRecordPO po) {
        MemoryRecordDTO dto = new MemoryRecordDTO();
        BeanUtils.copyProperties(po, dto);
        return dto;
    }
}

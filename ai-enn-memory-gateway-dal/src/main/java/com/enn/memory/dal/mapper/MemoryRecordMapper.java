package com.enn.memory.dal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.enn.memory.dal.po.MemoryRecordPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 内存记录 Mapper 接口
 * 继承 BaseMapper 获取 MyBatis-Plus 基础 CRUD 能力
 */
@Mapper
public interface MemoryRecordMapper extends BaseMapper<MemoryRecordPO> {
    // BaseMapper 自动提供基础 CRUD 方法:
    // - insert(T entity)
    // - deleteById(Serializable id)
    // - updateById(T entity)
    // - selectById(Serializable id)
    // - selectList(Wrapper<T> queryWrapper)
    // - selectPage(IPage<T> page, Wrapper<T> queryWrapper)
    // - count()
    // 等等...
}

package com.enn.memory.dal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.enn.memory.dal.po.DocumentPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis-Plus Mapper for Document operations.
 * Extends BaseMapper for automatic CRUD operations.
 *
 * MyBatis-Plus BaseMapper provides:
 * - insert(DocumentPO)
 * - deleteById(Serializable)
 * - updateById(DocumentPO)
 * - selectById(Serializable)
 * - selectList(Wrapper)
 * - selectCount(Wrapper)
 * - selectPage(IPage, Wrapper)
 * - etc.
 */
@Mapper
public interface DocumentMapper extends BaseMapper<DocumentPO> {
    // All standard CRUD methods are automatically provided by BaseMapper<DocumentPO>
    // No custom methods needed - use QueryWrapper/LambdaQueryWrapper for custom queries
}

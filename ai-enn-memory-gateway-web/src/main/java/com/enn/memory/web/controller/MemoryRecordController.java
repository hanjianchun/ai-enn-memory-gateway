package com.enn.memory.web.controller;

import com.enn.memory.biz.service.MemoryRecordService;
import com.enn.memory.facade.dto.MemoryRecordDTO;
import com.enn.memory.common.result.PageResponse;
import com.enn.memory.common.result.Result;
import com.enn.memory.web.request.MemoryRecordCreateRequest;
import com.enn.memory.web.request.MemoryRecordQueryRequest;
import com.enn.memory.web.request.MemoryRecordUpdateRequest;
import com.enn.memory.web.response.MemoryRecordResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 内存记录控制器
 * 提供 RESTful API 接口
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/memory-record")
@Tag(name = "内存记录管理", description = "内存记录的 CRUD 操作")
public class MemoryRecordController {

    @Autowired
    private MemoryRecordService memoryRecordService;

    /**
     * 创建内存记录
     */
    @PostMapping
    @Operation(summary = "创建内存记录", description = "创建一条新的内存记录")
    public Result<MemoryRecordResponse> create(@Valid @RequestBody MemoryRecordCreateRequest request) {
        log.info("创建内存记录请求, request={}", request);
        MemoryRecordDTO dto = memoryRecordService.create(request.getContent(), request.getTimestamp());
        MemoryRecordResponse response = new MemoryRecordResponse();
        BeanUtils.copyProperties(dto, response);
        log.info("创建内存记录成功, id={}", response.getId());
        return Result.success(response);
    }

    /**
     * 查询单条记录
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询单条记录", description = "根据 ID 查询单条内存记录")
    public Result<MemoryRecordResponse> getById(
            @Parameter(description = "记录 ID") @PathVariable Long id
    ) {
        log.info("查询内存记录请求, id={}", id);
        MemoryRecordDTO dto = memoryRecordService.getById(id);
        MemoryRecordResponse response = new MemoryRecordResponse();
        BeanUtils.copyProperties(dto, response);
        log.info("查询内存记录成功, id={}", id);
        return Result.success(response);
    }

    /**
     * 更新记录
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新记录", description = "更新已有的内存记录")
    public Result<MemoryRecordResponse> update(
            @Parameter(description = "记录 ID") @PathVariable Long id,
            @Valid @RequestBody MemoryRecordUpdateRequest request
    ) {
        log.info("更新内存记录请求, id={}, request={}", id, request);
        request.setId(id);
        MemoryRecordDTO dto = memoryRecordService.update(id, request.getContent());
        MemoryRecordResponse response = new MemoryRecordResponse();
        BeanUtils.copyProperties(dto, response);
        log.info("更新内存记录成功, id={}", id);
        return Result.success(response);
    }

    /**
     * 删除记录
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除记录", description = "根据 ID 删除内存记录")
    public Result<Void> deleteById(
            @Parameter(description = "记录 ID") @PathVariable Long id
    ) {
        log.info("删除内存记录请求, id={}", id);
        int rows = memoryRecordService.deleteById(id);
        Result<Void> result = rows > 0
                ? Result.<Void>success()
                : Result.<Void>fail(404, "记录不存在");
        log.info("删除内存记录完成, id={}, rows={}, result={}", id, rows, result.getMessage());
        return result;
    }

    /**
     * 分页查询
     */
    @GetMapping
    @Operation(summary = "分页查询", description = "分页查询内存记录列表")
    public Result<PageResponse<MemoryRecordResponse>> list(@Valid MemoryRecordQueryRequest request) {
        log.info("查询内存记录列表请求, request={}", request);
        PageResponse<MemoryRecordDTO> dtoPage = memoryRecordService.list(request.getPageNum(), request.getPageSize());

        PageResponse<MemoryRecordResponse> response = PageResponse.<MemoryRecordResponse>builder()
                .list(dtoPage.getList().stream().map(dto -> {
                    MemoryRecordResponse r = new MemoryRecordResponse();
                    BeanUtils.copyProperties(dto, r);
                    return r;
                }).collect(java.util.stream.Collectors.toList()))
                .total(dtoPage.getTotal())
                .pageNum(dtoPage.getPageNum())
                .pageSize(dtoPage.getPageSize())
                .build();

        log.info("查询内存记录列表成功, total={}", response.getTotal());
        return Result.success(response);
    }
}

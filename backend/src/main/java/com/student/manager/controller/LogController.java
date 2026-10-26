package com.student.manager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.manager.common.Result;
import com.student.manager.entity.OperationLog;
import com.student.manager.service.LogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 操作日志控制器
 *
 * 注意：这个 Controller 没有使用 Service 层的自定义方法
 * 而是直接在 Controller 中构造查询条件并调用 logService.page()
 * 因为日志查询比较简单，不需要额外的业务逻辑
 *
 * 【这种写法好不好？】
 * 严格来说不符合分层规范（查询逻辑应该放在 Service 层）
 * 但对于简单的查询场景，直接写在 Controller 中也可以接受
 * 如果查询逻辑变复杂，建议移到 Service 层
 */
@Tag(name = "操作日志")
@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class LogController {

    private final LogService logService;

    @Operation(summary = "日志列表")
    @GetMapping
    @PreAuthorize("hasAuthority('system:log:list')")
    public Result<IPage<OperationLog>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        // 构造查询条件
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            // 按操作人或模块名模糊搜索
            wrapper.like(OperationLog::getOperator, keyword)
                   .or().like(OperationLog::getModule, keyword);
        }
        // 按操作时间倒序（最新的在前）
        wrapper.orderByDesc(OperationLog::getCreateTime);
        // 执行分页查询
        return Result.ok(logService.page(new Page<>(page, pageSize), wrapper));
    }
}

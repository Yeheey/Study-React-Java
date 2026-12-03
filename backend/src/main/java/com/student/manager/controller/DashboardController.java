package com.student.manager.controller;

import com.student.manager.common.Result;
import com.student.manager.mapper.StudentMapper;
import com.student.manager.mapper.SysDictMapper;
import com.student.manager.mapper.SysRoleMapper;
import com.student.manager.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final StudentMapper studentMapper;
    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysDictMapper dictMapper;

    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('dashboard:view')")
    public Result<Map<String, Long>> getStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("studentCount", studentMapper.selectCount(null));
        stats.put("userCount", userMapper.selectCount(null));
        stats.put("roleCount", roleMapper.selectCount(null));
        stats.put("dictCount", dictMapper.selectCount(null));
        return Result.ok(stats);
    }
}

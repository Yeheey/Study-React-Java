package com.student.manager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.student.manager.dto.LoginRequest;
import com.student.manager.dto.LoginResponse;
import com.student.manager.entity.SysUser;

/**
 * 认证服务接口
 *
 * 【为什么 Service 层要定义接口？】
 * 这是 Java 后端的经典设计模式：面向接口编程
 * - 接口（IService）：定义"能做什么"（方法签名）
 * - 实现类（ServiceImpl）：定义"怎么做"（具体逻辑）
 *
 * 好处：
 * 1. Controller 只依赖接口，不依赖具体实现 → 方便切换实现（如换一种认证方式）
 * 2. 方便单元测试时 Mock（模拟一个假实现）
 *
 * 类似前端 TypeScript 中的：
 *   interface AuthService { login(req): Promise<res> }
 *   class AuthServiceImpl implements AuthService { ... }
 *
 * 【IService<SysUser>】
 * MyBatis-Plus 提供的通用 Service 接口，继承后自动获得：
 *   - save(entity)           → 插入一条记录
 *   - saveBatch(list)        → 批量插入
 *   - removeById(id)         → 根据 ID 删除（逻辑删除）
 *   - updateById(entity)     → 根据 ID 更新
 *   - getById(id)            → 根据 ID 查询
 *   - getOne(wrapper)        → 查询单条记录
 *   - list(wrapper)          → 查询列表
 *   - page(page, wrapper)    → 分页查询
 *   - count(wrapper)         → 统计数量
 */
public interface AuthService extends IService<SysUser> {
    /** 用户登录，返回 JWT 令牌和用户信息 */
    LoginResponse login(LoginRequest request);
    /** 根据用户名获取用户信息（不含密码） */
    SysUser getUserInfo(String username);
}

package com.student.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.student.manager.common.BusinessException;
import com.student.manager.dto.UserCreateRequest;
import com.student.manager.dto.UserUpdateRequest;
import com.student.manager.entity.SysUser;
import com.student.manager.mapper.SysUserMapper;
import com.student.manager.mapper.SysUserRoleMapper;
import com.student.manager.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 系统用户服务实现类
 *
 * 【@Transactional 事务注解】
 * 标记在方法上，表示该方法内的所有数据库操作要么全部成功，要么全部回滚
 * 类似前端中的 Promise.all()：一个失败则全部失败
 *
 * 例如 deleteUser 方法：
 *   1. 删除用户 → 2. 删除用户的角色关联
 *   如果第 1 步成功但第 2 步失败，没有 @Transactional 的话用户就被删了但角色关联还在
 *   有了 @Transactional，第 2 步失败时第 1 步也会回滚（用户不会被删除）
 */
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    /** 密码编码器（BCrypt 加密） */
    private final PasswordEncoder passwordEncoder;
    /** 用户-角色关联表 Mapper（用于分配角色） */
    private final SysUserRoleMapper userRoleMapper;

    /**
     * 分页查询用户列表
     *
     * 【LambdaQueryWrapper 详解】
     * 类似前端中的查询构造器（如 Prisma 的 where 条件）
     * .like(SysUser::getUsername, keyword) → WHERE username LIKE '%keyword%'
     * .or() → OR 条件
     * .orderByDesc(SysUser::getCreateTime) → ORDER BY create_time DESC
     *
     * 使用 Lambda 表达式（方法引用）而不是字符串指定字段名
     * 好处：编译时检查，字段改名后 IDE 自动提示错误
     */
    @Override
    public IPage<SysUser> pageList(String keyword, int page, int pageSize) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        // 如果有搜索关键字，按用户名或昵称模糊匹配
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysUser::getUsername, keyword).or().like(SysUser::getNickname, keyword);
        }
        // 按创建时间倒序排列（最新的在前面）
        wrapper.orderByDesc(SysUser::getCreateTime);
        // 执行分页查询
        IPage<SysUser> result = page(new Page<>(page, pageSize), wrapper);
        // 清除密码字段后再返回（安全考虑，永远不要把密码哈希返回给前端）
        result.getRecords().forEach(u -> u.setPassword(null));
        return result;
    }

    /**
     * 创建新用户
     * @Transactional 保证用户名唯一性检查和插入操作在同一个事务中
     */
    @Override
    @Transactional
    public void createUser(UserCreateRequest request) {
        // 检查用户名是否已存在
        long count = count(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        // 密码必须加密后再存储（BCrypt 每次加密结果不同，但 matches 可以正确验证）
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        // 如果前端没传 status，默认为 1（正常）
        user.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        save(user);
    }

    @Override
    public void updateUser(Long id, UserUpdateRequest request) {
        SysUser user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }
        updateById(user);
    }

    /**
     * 删除用户
     * @Transactional 保证删除用户和删除角色关联是原子操作
     */
    @Override
    @Transactional
    public void deleteUser(Long id) {
        // 逻辑删除用户（BaseEntity 的 @TableLogic 使 removeById 变成 UPDATE deleted=1）
        removeById(id);
        // 同时清除该用户的所有角色关联
        userRoleMapper.deleteByUserId(id);
    }

    @Override
    public void resetPassword(Long id) {
        SysUser user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        // 重置为默认密码 "123456"（加密后存储）
        user.setPassword(passwordEncoder.encode("123456"));
        updateById(user);
    }

    /**
     * 给用户分配角色
     * 采用"先删后增"策略：先删除所有角色关联，再重新插入
     * 这比"对比差异后增删"更简单可靠
     */
    @Override
    @Transactional
    public void assignRoles(Long userId, java.util.List<Long> roleIds) {
        // 先删除该用户的所有角色关联
        userRoleMapper.deleteByUserId(userId);
        // 再逐个插入新的角色关联
        if (roleIds != null) {
            for (Long roleId : roleIds) {
                userRoleMapper.insert(userId, roleId);
            }
        }
    }
}

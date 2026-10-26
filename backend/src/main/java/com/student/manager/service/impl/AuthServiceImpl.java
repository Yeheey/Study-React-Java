package com.student.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.student.manager.common.BusinessException;
import com.student.manager.dto.LoginRequest;
import com.student.manager.dto.LoginResponse;
import com.student.manager.entity.SysUser;
import com.student.manager.mapper.SysUserMapper;
import com.student.manager.security.JwtTokenProvider;
import com.student.manager.security.SecurityUser;
import com.student.manager.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * 认证服务实现类
 *
 * 【ServiceImpl<SysUserMapper, SysUser>】
 * MyBatis-Plus 提供的 Service 基类，泛型含义：
 *   - SysUserMapper：使用哪个 Mapper 操作数据库
 *   - SysUser：操作哪个实体
 * 继承后自动获得 save、remove、update、getById 等方法
 *
 * 【@RequiredArgsConstructor】
 * Lombok 注解：为所有 final 字段生成构造函数
 * Spring 通过构造函数自动注入依赖（推荐方式，比 @Autowired 更好）
 * 类似前端中 constructor(private authService: AuthService) 的依赖注入
 *
 * 【登录流程详解】
 * 1. 前端发送 POST /api/auth/login { username, password }
 * 2. AuthenticationManager.authenticate() 触发认证流程
 * 3. Spring Security 调用 UserDetailsServiceImpl.loadUserByUsername() 加载用户
 * 4. 用 PasswordEncoder 验证密码是否匹配
 * 5. 认证成功 → 生成 JWT 令牌 → 返回给前端
 * 6. 认证失败 → 抛出 BadCredentialsException → 被 GlobalExceptionHandler 捕获
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements AuthService {

    /**
     * 认证管理器（Spring Security 提供）
     * 负责协调认证流程：加载用户 → 验证密码 → 生成认证对象
     */
    private final AuthenticationManager authenticationManager;
    /** JWT 令牌工具（负责生成和验证 token） */
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public LoginResponse login(LoginRequest request) {
        // 第一步：执行认证（内部会调用 UserDetailsServiceImpl.loadUserByUsername）
        // UsernamePasswordAuthenticationToken 封装了用户名和密码
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        // 第二步：将认证结果存入 SecurityContext（类似前端登录后把用户信息存到全局 store）
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 第三步：从认证对象中获取 SecurityUser（包含用户名、权限等信息）
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();

        // 第四步：生成 JWT 令牌
        String token = jwtTokenProvider.generateToken(securityUser);

        // 第五步：查询用户详细信息（昵称、头像等，SecurityUser 中没有这些字段）
        SysUser user = getOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername()));

        // 第六步：组装响应数据返回给前端
        return LoginResponse.builder()
                .token(token)
                .username(securityUser.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .permissions(securityUser.getPermissions())
                .build();
    }

    @Override
    public SysUser getUserInfo(String username) {
        SysUser user = getOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        // 安全考虑：返回给前端时清除密码字段（即使已经加密）
        user.setPassword(null);
        return user;
    }
}

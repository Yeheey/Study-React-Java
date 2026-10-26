package com.student.manager.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.student.manager.entity.SysMenu;
import com.student.manager.entity.SysRole;
import com.student.manager.entity.SysUser;
import com.student.manager.mapper.SysMenuMapper;
import com.student.manager.mapper.SysRoleMapper;
import com.student.manager.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户详情服务实现类（实现 Spring Security 的 UserDetailsService 接口）
 *
 * 【核心职责】
 * 根据用户名从数据库加载完整的用户信息（包括角色和权限）
 * 这个类在登录认证和每次请求时都会被调用：
 *   - 登录时：AuthenticationManager.authenticate() 会调用 loadUserByUsername()
 *   - 每次请求时：JwtAuthenticationFilter 解析 token 后也会调用 loadUserByUsername()
 *
 * 【RBAC 权限查询流程】
 * 用户名 → 查 sys_user 表获取用户 → 查 sys_user_role 表获取角色
 *        → 查 sys_role_menu 表获取菜单/权限 → 组装成 SecurityUser 对象
 *
 * 【@Service】
 * 和 @Component 类似，但语义上表示这是一个业务服务层组件
 * Spring 会自动创建实例并管理生命周期
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysMenuMapper menuMapper;

    /**
     * 根据用户名加载用户信息（Spring Security 认证的核心方法）
     *
     * @param username 用户名（从登录表单或 JWT 令牌中解析出来的）
     * @return UserDetails 对象（包含用户信息、角色、权限）
     * @throws UsernameNotFoundException 用户不存在时抛出
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 第一步：根据用户名查询用户（类似前端 API: GET /api/users?username=xxx）
        // LambdaQueryWrapper 是 MyBatis-Plus 提供的类型安全的查询构造器
        // 类似前端的 .where({ username: xxx }) 链式调用
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));

        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        // 第二步：构建 SecurityUser 对象（填充基本信息）
        SecurityUser securityUser = new SecurityUser();
        securityUser.setId(user.getId());
        securityUser.setUsername(user.getUsername());
        securityUser.setPassword(user.getPassword());
        securityUser.setStatus(user.getStatus());

        // 第三步：查询该用户的所有角色（通过 sys_user_role 关联表）
        List<SysRole> roles = roleMapper.selectRolesByUserId(user.getId());
        Set<SimpleGrantedAuthority> authorities = new HashSet<>();
        Set<String> permissions = new HashSet<>();

        // 第四步：遍历每个角色，查询该角色拥有的菜单/权限
        for (SysRole role : roles) {
            // 添加角色权限（格式：ROLE_ + roleKey），如 ROLE_admin
            // Spring Security 中角色和权限是两种不同的概念：
            //   - 角色：ROLE_xxx，用于 hasRole('admin') 判断
            //   - 权限：xxx:xxx:xxx，用于 hasAuthority('system:user:list') 判断
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getRoleKey()));

            // 查询该角色关联的所有菜单
            List<SysMenu> menus = menuMapper.selectMenusByRoleId(role.getId());
            for (SysMenu menu : menus) {
                // 只处理有权限标识的菜单（按钮级别的权限，如 "system:user:list"）
                if (menu.getPerms() != null && !menu.getPerms().isEmpty()) {
                    permissions.add(menu.getPerms());
                    authorities.add(new SimpleGrantedAuthority(menu.getPerms()));
                }
            }
        }

        securityUser.setAuthorities(authorities);
        securityUser.setPermissions(permissions);

        return securityUser;
    }
}

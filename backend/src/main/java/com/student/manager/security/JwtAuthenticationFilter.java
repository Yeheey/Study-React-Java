package com.student.manager.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器（每次 HTTP 请求都会经过这个过滤器）
 *
 * 【过滤器链概念】
 * 类似前端中的中间件（Express/Koa 的 middleware）：
 *   请求 → Filter1 → Filter2 → ... → Controller
 * 每个 Filter 可以拦截请求，做一些检查或修改，然后决定是否放行
 *
 * 【OncePerRequestFilter】
 * Spring 提供的过滤器基类，保证每个请求只执行一次过滤逻辑
 * （在请求转发等场景下，普通 Filter 可能被执行多次）
 *
 * 【工作流程】
 * 1. 从请求头中提取 JWT 令牌（Authorization: Bearer xxx）
 * 2. 验证令牌是否有效（签名正确、未过期）
 * 3. 从令牌中解析出用户名
 * 4. 通过用户名加载完整的用户信息（包括权限）
 * 5. 将用户信息设置到 Spring Security 上下文中
 * 6. 后续 Controller 就可以通过 SecurityContextHolder 获取当前用户
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    /**
     * UserDetailsService 是 Spring Security 的核心接口
     * 用于根据用户名加载用户信息，具体实现在 UserDetailsServiceImpl 中
     * 类似前端的 "根据 username 调用 API 获取用户详情"
     */
    private final UserDetailsService userDetailsService;

    /**
     * 核心过滤方法：每次请求都会执行
     *
     * @param request     HTTP 请求对象
     * @param response    HTTP 响应对象
     * @param filterChain 过滤器链，调用 doFilter 把请求传给下一个过滤器
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // 第一步：从请求头中提取 JWT 令牌
        String token = resolveToken(request);

        // 第二步：如果令牌存在且有效，则设置认证信息
        if (StringUtils.hasText(token) && jwtTokenProvider.validateToken(token)) {
            // 从令牌中解析出用户名
            String username = jwtTokenProvider.getUsernameFromToken(token);
            // 根据用户名加载完整的用户信息（包含权限列表）
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // 创建认证对象（类似前端登录成功后把用户信息存到 Vuex/Pinia）
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            // 将认证信息存入 SecurityContext（Spring Security 的线程级上下文）
            // 后续代码可以通过 SecurityContextHolder.getContext().getAuthentication() 获取当前用户
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        // 第三步：无论认证成功与否，都把请求传递给下一个过滤器
        // 如果没带 token 或 token 无效，后续的 @PreAuthorize 会拒绝访问
        filterChain.doFilter(request, response);
    }

    /**
     * 从请求头中提取 JWT 令牌
     * 格式：Authorization: Bearer <token>
     * 返回去掉 "Bearer " 前缀后的纯 token 字符串
     */
    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}

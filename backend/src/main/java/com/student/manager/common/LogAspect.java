package com.student.manager.common;

import com.student.manager.entity.OperationLog;
import com.student.manager.service.LogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 操作日志切面（AOP - 面向切面编程）
 *
 * 【AOP 是什么？对前端开发者怎么理解？】
 * 类似前端中的：
 *   - axios 请求拦截器：在每个请求发出前/后统一做一些事情
 *   - React 的 HOC（高阶组件）：包裹组件，注入额外逻辑
 *   - Vue 的全局守卫：在路由切换时统一做权限检查
 *
 * AOP 的核心思想：把通用逻辑（如日志记录）从业务代码中抽离出来，自动"织入"到目标方法
 *
 * 【工作流程】
 * 1. Controller 方法上标注了 @Log(module="用户管理", type="新增")
 * 2. 请求进来时，Spring AOP 自动拦截这个方法
 * 3. 执行 @Around 中的逻辑：记录开始时间、获取请求信息
 * 4. 调用 point.proceed() 执行真正的业务方法
 * 5. 记录执行结果（成功/失败）、耗时，保存到数据库
 *
 * 【@Aspect】标记为 AOP 切面类
 * 【@Component】让 Spring 管理这个类的生命周期（自动创建实例并注入依赖）
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private final LogService logService;
    /**
     * ObjectMapper 是 Jackson 库的核心类，用于 Java 对象和 JSON 之间的转换
     * 类似前端的 JSON.stringify() / JSON.parse()
     */
    private final ObjectMapper objectMapper;

    /**
     * 环绕通知：在目标方法执行前后都可以插入逻辑
     *
     * 【@Around 的值是一个切点表达式】
     * "@annotation(com.student.manager.common.Log)" 表示：
     *   拦截所有标注了 @Log 注解的方法
     *
     * 【ProceedingJoinPoint】
     * 代表被拦截的目标方法，可以：
     *   - 获取方法签名、参数
     *   - 调用 proceed() 执行原方法
     *   - 修改返回值
     */
    @Around("@annotation(com.student.manager.common.Log)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long start = System.currentTimeMillis();
        OperationLog operationLog = new OperationLog();

        try {
            // 获取方法签名（类似 JS 中的 function.name，可以拿到方法名、参数等信息）
            MethodSignature signature = (MethodSignature) point.getSignature();
            Method method = signature.getMethod();
            // 获取方法上的 @Log 注解实例，读取 module 和 type 属性值
            Log logAnnotation = method.getAnnotation(Log.class);

            operationLog.setModule(logAnnotation.module());
            operationLog.setType(logAnnotation.type());
            // 记录完整的方法路径，如 "com.student.manager.controller.UserController.create"
            operationLog.setMethod(point.getTarget().getClass().getName() + "." + method.getName());

            // 获取当前 HTTP 请求（类似前端中的 request 对象）
            // RequestContextHolder 是 Spring 提供的线程绑定机制，可以在任何地方获取当前请求
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                operationLog.setUrl(request.getRequestURI());
                operationLog.setIp(getClientIp(request));
            }

            // 从 Spring Security 上下文中获取当前登录用户（类似前端从 store 中获取用户信息）
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null) {
                operationLog.setOperator(auth.getName());
            }

            // 执行目标方法（真正执行业务逻辑）
            Object result = point.proceed();
            // 记录成功状态和耗时
            operationLog.setStatus(1);
            operationLog.setCostTime(System.currentTimeMillis() - start);
            operationLog.setCreateTime(LocalDateTime.now());
            // 异步保存日志到数据库
            logService.save(operationLog);
            return result;
        } catch (Throwable e) {
            // 如果业务方法抛异常，记录失败状态和错误信息
            operationLog.setStatus(0);
            operationLog.setCostTime(System.currentTimeMillis() - start);
            operationLog.setCreateTime(LocalDateTime.now());
            operationLog.setErrorMsg(e.getMessage());
            logService.save(operationLog);
            // 继续向上抛出异常，让 GlobalExceptionHandler 处理
            throw e;
        }
    }

    /**
     * 获取客户端真实 IP 地址
     *
     * 【为什么要这么复杂？】
     * 如果应用部署在 Nginx/CDN 后面，request.getRemoteAddr() 拿到的是代理服务器的 IP
     * 需要从请求头中获取真实客户端 IP：
     *   - X-Forwarded-For：标准代理头，格式为 "client, proxy1, proxy2"
     *   - X-Real-IP：Nginx 自定义头，直接是客户端 IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // X-Forwarded-For 可能包含多个 IP（经过多层代理），取第一个就是客户端真实 IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}

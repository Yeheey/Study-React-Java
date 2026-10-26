package com.student.manager.common;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器（类似前端 axios 响应拦截器中的 error handler）
 *
 * 【核心思想】
 * 前端发请求 → 后端 Controller 处理 → 如果抛异常 → 被这里的方法捕获 → 返回统一格式的 Result
 *
 * 这样前端不需要在每个请求中单独处理不同类型的异常，统一从 Result 的 code 和 msg 判断即可
 *
 * 【@RestControllerAdvice】
 * = @ResponseBody + @ControllerAdvice
 * - @ControllerAdvice：全局控制器增强，可以定义 @ExceptionHandler 方法
 * - @ResponseBody：方法返回值自动序列化为 JSON（类似前端 res.json()）
 *
 * 【@Slf4j】
 * Lombok 提供的日志注解，自动生成 log 对象，等价于：
 *   private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
 * 类似前端的 console.log，但功能更强大（支持日志级别、输出到文件等）
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常（可预期的错误，如"用户名已存在"、"数据不存在"等）
     * HTTP 状态码仍然是 200，但 Result 中的 code 会是具体的业务错误码
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }

    /**
     * 处理参数校验异常（@Valid 校验失败时触发）
     * 例如：LoginRequest 中 @NotBlank(message = "用户名不能为空") 校验不通过
     *
     * 【@ResponseStatus(HttpStatus.BAD_REQUEST)】
     * 设置 HTTP 响应状态码为 400，告诉前端这是一个客户端错误
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e) {
        // 把所有字段的校验错误信息拼接成一个字符串，用 "; " 分隔
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("参数校验失败");
        return Result.fail(400, message);
    }

    /**
     * 处理参数绑定异常（URL 参数或表单参数绑定到对象失败时触发）
     * 和上面的 MethodArgumentNotValidException 类似，但触发场景不同：
     * - MethodArgumentNotValidException：@RequestBody JSON 校验失败
     * - BindException：表单参数 / URL 参数绑定失败
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleBindException(BindException e) {
        String message = e.getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("参数绑定失败");
        return Result.fail(400, message);
    }

    /**
     * 处理认证失败异常（用户名或密码错误）
     * Spring Security 在认证失败时会抛出 BadCredentialsException
     * HTTP 状态码 401 = Unauthorized（未认证）
     */
    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleBadCredentialsException(BadCredentialsException e) {
        return Result.fail(401, "用户名或密码错误");
    }

    /**
     * 处理权限不足异常（已登录但没有访问权限）
     * HTTP 状态码 403 = Forbidden（禁止访问）
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<Void> handleAccessDeniedException(AccessDeniedException e) {
        return Result.fail(403, "没有权限访问");
    }

    /**
     * 兜底异常处理（捕获所有未被上面方法处理的异常）
     * 类似前端 try-catch 中最后的 catch(error) { console.error(error) }
     *
     * 【HttpServletRequest】
     * Spring 会自动注入当前请求对象，可以获取请求 URL、IP 等信息
     * 用于记录日志，方便排查问题
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常, URL: {}", request.getRequestURI(), e);
        return Result.fail("系统内部错误");
    }
}

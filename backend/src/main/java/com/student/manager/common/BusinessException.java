package com.student.manager.common;

import lombok.Getter;

/**
 * 业务异常类（类似前端中自定义的 BusinessError，用于区分"可预期的业务错误"和"系统崩溃"）
 *
 * 【继承关系】
 * RuntimeException → Exception → Throwable
 * RuntimeException 是"非受检异常"，不需要在方法签名中用 throws 声明
 * 这意味着调用方不需要强制 try-catch，由全局异常处理器统一捕获
 *
 * 【使用场景举例】
 * - 用户名已存在 → throw new BusinessException("用户名已存在")
 * - 没有权限 → throw new BusinessException(403, "没有权限访问")
 *
 * 这些异常会被 GlobalExceptionHandler 捕获并转成统一的 Result 格式返回给前端
 */
@Getter
public class BusinessException extends RuntimeException {
    /** 错误码，对应 Result 中的 code 字段 */
    private final int code;

    /** 默认 500 错误码 */
    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    /** 自定义错误码 */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}

package com.student.manager.common;

import lombok.Data;

/**
 * 统一响应结果封装类（类似前端 axios 响应拦截器中统一封装的 { code, msg, data } 结构）
 *
 * 【泛型 <T>】
 * Java 的泛型和 TypeScript 的泛型概念一致：
 *   Result<String> 表示 data 字段是 String 类型
 *   Result<List<Student>> 表示 data 字段是 Student 列表
 *
 * 【@Data 注解】
 * Lombok 提供的注解，自动生成 getter/setter/toString/equals/hashCode 方法
 * 相当于前端 class 中写了一堆 this.xxx = xxx 的样板代码，Lombok 帮你省掉
 *
 * 【为什么需要这个类？】
 * 后端所有接口都返回统一格式 { code, msg, data }，前端拿到后可以统一处理：
 *   - code === 200 → 成功，使用 data
 *   - code !== 200 → 失败，弹出 msg 提示
 */
@Data
public class Result<T> {
    /** 状态码：200 成功，400 参数错误，401 未认证，403 无权限，500 服务器错误 */
    private int code;
    /** 提示信息，前端可以用来做 toast 提示 */
    private String msg;
    /** 实际数据，类型由泛型 T 决定 */
    private T data;

    /**
     * 成功响应 - 带数据（类似前端 return { code: 200, msg: 'success', data: xxx }）
     *
     * 【静态方法 + 泛型】
     * static <T> 表示这是一个静态泛型方法，T 的类型由传入的参数推断
     */
    public static <T> Result<T> ok(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("success");
        result.setData(data);
        return result;
    }

    /** 成功响应 - 不带数据（用于删除、更新等不需要返回数据的操作） */
    public static <T> Result<T> ok() {
        return ok(null);
    }

    /** 失败响应 - 默认 500 错误码 */
    public static <T> Result<T> fail(String msg) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMsg(msg);
        return result;
    }

    /** 失败响应 - 自定义错误码（如 400 参数错误、401 未登录等） */
    public static <T> Result<T> fail(int code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }
}

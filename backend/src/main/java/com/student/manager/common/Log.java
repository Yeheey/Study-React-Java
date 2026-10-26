package com.student.manager.common;

import java.lang.annotation.*;

/**
 * 自定义操作日志注解（类似前端中的自定义装饰器 / 高阶函数）
 *
 * 【什么是注解（Annotation）？】
 * Java 注解类似于 TypeScript 的装饰器（Decorator），是一种元数据标记
 * 放在方法上后，AOP 切面（LogAspect）会自动拦截带有此注解的方法并记录日志
 *
 * 【使用方式】
 * 在 Controller 方法上加 @Log(module = "用户管理", type = "新增")
 * LogAspect 就会自动记录：谁在什么时间调用了哪个接口、耗时多少、是否成功
 *
 * 【三个元注解的含义】
 * @Target(ElementType.METHOD)    → 只能用在方法上（类似 TS 装饰器的 target 限制）
 * @Retention(RetentionPolicy.RUNTIME) → 运行时保留，可以通过反射读取
 * @Documented                     → 会出现在 JavaDoc 文档中
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {
    /** 模块名称，如 "用户管理"、"学生管理" */
    String module() default "";
    /** 操作类型，如 "新增"、"修改"、"删除" */
    String type() default "";
}

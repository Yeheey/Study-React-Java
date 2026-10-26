package com.student.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志实体类（对应数据库 sys_operation_log 表）
 *
 * 【注意：这个类没有继承 BaseEntity】
 * 因为日志表不需要逻辑删除（deleted）和更新时间（updateTime）字段
 * 日志是只增不改的，只需要记录即可
 *
 * 日志数据由 LogAspect（AOP 切面）自动记录，不需要手动调用
 */
@Data
@TableName("sys_operation_log")
public class OperationLog {
    /** 主键 ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 操作人（登录用户名） */
    private String operator;
    /** 操作模块，如 "用户管理" */
    private String module;
    /** 操作类型，如 "新增"、"删除" */
    private String type;
    /** 调用的方法全路径，如 "com.student.manager.controller.UserController.create" */
    private String method;
    /** 请求 URL */
    private String url;
    /** 客户端 IP 地址 */
    private String ip;
    /** 操作状态：1=成功，0=失败 */
    private Integer status;
    /** 耗时（毫秒），用于性能监控 */
    private Long costTime;
    /** 错误信息（操作失败时记录异常消息） */
    private String errorMsg;
    /** 操作时间 */
    private LocalDateTime createTime;
}

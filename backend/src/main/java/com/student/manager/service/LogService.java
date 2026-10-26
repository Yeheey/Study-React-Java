package com.student.manager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.student.manager.entity.OperationLog;

/**
 * 操作日志服务接口
 * 只继承了 IService 的基础方法（save、list、page 等），没有自定义方法
 * 日志的写入由 LogAspect（AOP 切面）自动完成
 */
public interface LogService extends IService<OperationLog> {
}

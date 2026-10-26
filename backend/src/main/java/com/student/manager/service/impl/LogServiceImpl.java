package com.student.manager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.student.manager.entity.OperationLog;
import com.student.manager.mapper.OperationLogMapper;
import com.student.manager.service.LogService;
import org.springframework.stereotype.Service;

/**
 * 操作日志服务实现类
 * 只继承了 ServiceImpl 的基础方法，没有额外业务逻辑
 * 日志的写入由 LogAspect（AOP 切面）调用 logService.save() 完成
 */
@Service
public class LogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements LogService {
}

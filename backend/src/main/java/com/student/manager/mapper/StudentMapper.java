package com.student.manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.student.manager.entity.Student;
import org.apache.ibatis.annotations.Mapper;

/**
 * 学生 Mapper 接口
 * 继承 BaseMapper 获得所有基础 CRUD 方法，无需自定义任何 SQL
 */
@Mapper
public interface StudentMapper extends BaseMapper<Student> {
}

package com.student.manager.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.student.manager.entity.Student;

import java.util.List;

/**
 * 学生服务接口
 */
public interface StudentService extends IService<Student> {
    /** 分页查询学生列表 */
    IPage<Student> pageList(String keyword, int page, int pageSize);
    /** 创建学生 */
    void createStudent(Student student);
    /** 更新学生 */
    void updateStudent(Long id, Student student);
    /** 删除学生 */
    void deleteStudent(Long id);
    /** 查询所有学生（用于导出 Excel，不分页） */
    List<Student> listForExport(String keyword);
    /** 批量导入学生 */
    void importStudents(List<Student> students);
}

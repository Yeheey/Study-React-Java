package com.student.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.student.manager.entity.Student;
import com.student.manager.mapper.StudentMapper;
import com.student.manager.service.StudentService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 学生服务实现类
 */
@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    @Override
    public IPage<Student> pageList(String keyword, int page, int pageSize) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            // 按学号或姓名模糊搜索
            wrapper.like(Student::getStudentNo, keyword)
                   .or().like(Student::getName, keyword);
        }
        wrapper.orderByDesc(Student::getCreateTime);
        return page(new Page<>(page, pageSize), wrapper);
    }

    @Override
    public void createStudent(Student student) {
        save(student);
    }

    @Override
    public void updateStudent(Long id, Student student) {
        student.setId(id);
        updateById(student);
    }

    @Override
    public void deleteStudent(Long id) {
        removeById(id);
    }

    /**
     * 查询所有学生（不分页，用于导出 Excel）
     * 和 pageList 的查询条件一致，只是不分页
     */
    @Override
    public List<Student> listForExport(String keyword) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Student::getStudentNo, keyword)
                   .or().like(Student::getName, keyword);
        }
        return list(wrapper);
    }

    /**
     * 批量导入学生
     * saveBatch 是 MyBatis-Plus 提供的方法，内部使用批量 INSERT 语句，比循环 save 效率高
     */
    @Override
    public void importStudents(List<Student> students) {
        saveBatch(students);
    }
}

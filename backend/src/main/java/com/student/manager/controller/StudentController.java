package com.student.manager.controller;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.student.manager.common.Log;
import com.student.manager.common.Result;
import com.student.manager.dto.StudentExcelData;
import com.student.manager.entity.Student;
import com.student.manager.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 学生管理控制器
 *
 * 除了标准的 CRUD 接口外，还额外提供了：
 *   - GET  /api/students/export  → 导出学生列表为 Excel 文件
 *   - POST /api/students/import  → 从 Excel 文件批量导入学生
 *
 * 【Excel 导入导出使用 EasyExcel 库】
 * EasyExcel 是阿里巴巴开源的 Excel 处理库
 * 类似前端的 SheetJS（xlsx）库，但性能更好，API 更简洁
 */
@Tag(name = "学生管理")
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @Operation(summary = "学生列表")
    @GetMapping
    @PreAuthorize("hasAuthority('student:list')")
    public Result<IPage<Student>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(studentService.pageList(keyword, page, pageSize));
    }

    @Operation(summary = "学生详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('student:query')")
    public Result<Student> getById(@PathVariable Long id) {
        return Result.ok(studentService.getById(id));
    }

    @Operation(summary = "新增学生")
    @PostMapping
    @Log(module = "学生管理", type = "新增")
    @PreAuthorize("hasAuthority('student:add')")
    public Result<Void> create(@RequestBody Student student) {
        studentService.createStudent(student);
        return Result.ok();
    }

    @Operation(summary = "修改学生")
    @PutMapping("/{id}")
    @Log(module = "学生管理", type = "修改")
    @PreAuthorize("hasAuthority('student:edit')")
    public Result<Void> update(@PathVariable Long id, @RequestBody Student student) {
        studentService.updateStudent(id, student);
        return Result.ok();
    }

    @Operation(summary = "删除学生")
    @DeleteMapping("/{id}")
    @Log(module = "学生管理", type = "删除")
    @PreAuthorize("hasAuthority('student:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return Result.ok();
    }

    /**
     * 导出学生列表为 Excel 文件
     * GET /api/students/export?keyword=张
     *
     * 【 HttpServletResponse 】
     * 直接操作 HTTP 响应对象，设置响应头和写入文件流
     * 类似前端中 new Blob([data], { type: 'application/vnd...' }) + URL.createObjectURL
     * 但这里是后端直接生成文件流返回给浏览器下载
     *
     * 【响应头说明】
     * Content-Type: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet → Excel 文件类型
     * Content-disposition: attachment;filename*=utf-8''学生列表.xlsx → 告诉浏览器下载文件
     * filename*=utf-8'' 是 RFC 5987 标准，支持中文文件名
     */
    @Operation(summary = "导出学生")
    @GetMapping("/export")
    @Log(module = "学生管理", type = "导出")
    @PreAuthorize("hasAuthority('student:export')")
    public void export(HttpServletResponse response, @RequestParam(required = false) String keyword) throws IOException {
        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // URL 编码中文文件名（+ 替换为 %20 是因为 URL 编码规范）
        String fileName = URLEncoder.encode("学生列表", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        // 查询所有学生数据（不分页）
        List<Student> students = studentService.listForExport(keyword);
        // 将 Student 实体转换为 Excel DTO（只导出需要的字段，不导出 id、头像等）
        List<StudentExcelData> excelData = new ArrayList<>();
        for (Student s : students) {
            StudentExcelData d = new StudentExcelData();
            d.setStudentNo(s.getStudentNo());
            d.setName(s.getName());
            d.setGender(s.getGender());
            d.setAge(s.getAge());
            d.setClassName(s.getClassName());
            d.setMajor(s.getMajor());
            d.setPhone(s.getPhone());
            d.setEmail(s.getEmail());
            excelData.add(d);
        }

        // 使用 EasyExcel 写入响应流（自动生成 .xlsx 文件）
        EasyExcel.write(response.getOutputStream(), StudentExcelData.class).sheet("学生列表").doWrite(excelData);
    }

    /**
     * 导入学生（从 Excel 文件批量导入）
     * POST /api/students/import
     * Content-Type: multipart/form-data
     * Body: file=<Excel文件>
     *
     * 【MultipartFile】
     * Spring 提供的文件上传接口，类似前端中的 File / FormData
     * 前端用 FormData.append('file', fileObj) 发送，后端用 MultipartFile 接收
     *
     * 【导入流程】
     * 1. EasyExcel 读取上传的文件流 → 解析为 StudentExcelData 列表
     * 2. 将 StudentExcelData 转换为 Student 实体
     * 3. saveBatch 批量插入数据库
     */
    @Operation(summary = "导入学生")
    @PostMapping("/import")
    @Log(module = "学生管理", type = "导入")
    @PreAuthorize("hasAuthority('student:import')")
    public Result<Void> importStudents(@RequestParam("file") MultipartFile file) throws IOException {
        // 读取 Excel 文件（EasyExcel 自动按列名映射到 StudentExcelData 的字段）
        List<StudentExcelData> excelData = EasyExcel.read(file.getInputStream())
                .head(StudentExcelData.class).sheet().doReadSync();

        // 将 Excel DTO 转换为数据库实体
        List<Student> students = new ArrayList<>();
        for (StudentExcelData d : excelData) {
            Student s = new Student();
            s.setStudentNo(d.getStudentNo());
            s.setName(d.getName());
            s.setGender(d.getGender());
            s.setAge(d.getAge());
            s.setClassName(d.getClassName());
            s.setMajor(d.getMajor());
            s.setPhone(d.getPhone());
            s.setEmail(d.getEmail());
            students.add(s);
        }

        // 批量保存到数据库
        studentService.importStudents(students);
        return Result.ok();
    }
}

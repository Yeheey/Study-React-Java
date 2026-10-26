package com.student.manager.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 学生 Excel 数据 DTO（用于导入/导出 Excel 文件）
 *
 * 【EasyExcel 库】
 * 阿里巴巴开源的 Excel 处理库，类似前端的 SheetJS（xlsx）库
 * 通过注解定义 Excel 列和 Java 字段的映射关系
 *
 * 【@ExcelProperty("列名")】
 * 指定 Excel 表头的列名，导入时按列名匹配字段，导出时作为表头显示
 * 比如 @ExcelProperty("学号") 对应 Excel 中 "学号" 这一列
 */
@Data
public class StudentExcelData {
    @ExcelProperty("学号")
    private String studentNo;

    @ExcelProperty("姓名")
    private String name;

    @ExcelProperty("性别")
    private String gender;

    @ExcelProperty("年龄")
    private Integer age;

    @ExcelProperty("班级")
    private String className;

    @ExcelProperty("专业")
    private String major;

    @ExcelProperty("手机号")
    private String phone;

    @ExcelProperty("邮箱")
    private String email;
}

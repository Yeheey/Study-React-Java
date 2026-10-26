package com.student.manager.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.student.manager.entity.SysDict;

/**
 * 数据字典服务接口
 */
public interface SysDictService extends IService<SysDict> {
    /** 分页查询字典列表 */
    IPage<SysDict> pageList(String keyword, int page, int pageSize);
    /** 创建字典项 */
    void createDict(SysDict dict);
    /** 更新字典项 */
    void updateDict(Long id, SysDict dict);
    /** 删除字典项 */
    void deleteDict(Long id);
}

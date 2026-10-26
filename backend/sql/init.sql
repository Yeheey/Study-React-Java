CREATE DATABASE IF NOT EXISTS student_manager DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE student_manager;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(200) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像',
    status TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除 0:未删除 1:已删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '系统用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_key VARCHAR(50) NOT NULL UNIQUE COMMENT '角色标识',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    remark VARCHAR(255) COMMENT '备注',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '角色表';

-- 菜单表
CREATE TABLE IF NOT EXISTS sys_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    menu_type TINYINT COMMENT '类型 1:目录 2:菜单 3:按钮',
    icon VARCHAR(50) COMMENT '图标',
    path VARCHAR(200) COMMENT '路由路径',
    perms VARCHAR(100) COMMENT '权限标识',
    sort INT DEFAULT 0 COMMENT '排序',
    visible TINYINT DEFAULT 1 COMMENT '是否可见',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '菜单表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id)
) COMMENT '用户角色关联表';

-- 角色菜单关联表
CREATE TABLE IF NOT EXISTS sys_role_menu (
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, menu_id)
) COMMENT '角色菜单关联表';

-- 学生表
CREATE TABLE IF NOT EXISTS student (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_no VARCHAR(50) NOT NULL UNIQUE COMMENT '学号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender VARCHAR(10) COMMENT '性别',
    age INT COMMENT '年龄',
    class_name VARCHAR(50) COMMENT '班级',
    major VARCHAR(100) COMMENT '专业',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    address VARCHAR(255) COMMENT '地址',
    avatar VARCHAR(255) COMMENT '头像',
    status VARCHAR(20) DEFAULT NULL COMMENT '状态',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '学生表';

-- 字典表
CREATE TABLE IF NOT EXISTS sys_dict (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dict_name VARCHAR(100) NOT NULL COMMENT '字典名称',
    dict_type VARCHAR(100) NOT NULL COMMENT '字典类型',
    dict_value VARCHAR(200) NOT NULL COMMENT '字典值',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    remark VARCHAR(255) COMMENT '备注',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '字典表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS sys_operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    operator VARCHAR(50) COMMENT '操作人',
    module VARCHAR(50) COMMENT '操作模块',
    type VARCHAR(50) COMMENT '操作类型',
    method VARCHAR(255) COMMENT '请求方法',
    url VARCHAR(255) COMMENT '请求URL',
    ip VARCHAR(50) COMMENT 'IP地址',
    status TINYINT COMMENT '状态 1:成功 0:失败',
    cost_time BIGINT COMMENT '耗时(ms)',
    error_msg TEXT COMMENT '错误信息',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '操作日志表';

-- 初始化管理员账号 (密码: admin123)
INSERT INTO sys_user (username, password, nickname, status) VALUES
('admin', '$2b$10$PneJ3mfHGZy3K3EjDs5lF.MojJjH4UBSC.kw0VAqnNmIC4dC2F/HK', '超级管理员', 1);

-- 初始化角色
INSERT INTO sys_role (role_name, role_key, sort, status) VALUES
('超级管理员', 'admin', 1, 1),
('普通用户', 'user', 2, 1);

-- 初始化菜单（目录 + 页面菜单）
INSERT INTO sys_menu (parent_id, menu_name, menu_type, icon, path, perms, sort) VALUES
(0, '仪表盘', 2, 'DashboardOutlined', '/', 'dashboard:view', 1),
(0, '学生管理', 2, 'TeamOutlined', '/students', 'student:list', 2),
(0, '用户管理', 2, 'UserOutlined', '/users', 'system:user:list', 3),
(0, '系统管理', 1, 'SettingOutlined', '/system', 'system:menu:list', 4),
(4, '角色管理', 2, 'SafetyOutlined', '/system/roles', 'system:role:list', 1),
(4, '菜单管理', 2, 'MenuOutlined', '/system/menus', 'system:menu:list', 2),
(4, '字典管理', 2, 'BookOutlined', '/system/dicts', 'system:dict:list', 3),
(4, '操作日志', 2, 'FileTextOutlined', '/system/logs', 'system:log:list', 4);

-- 初始化按钮级权限菜单（menu_type=3）
INSERT INTO sys_menu (parent_id, menu_name, menu_type, perms, sort) VALUES
-- 学生管理按钮 (parent=2)
(2, '新增学生', 3, 'student:add', 1),
(2, '编辑学生', 3, 'student:edit', 2),
(2, '删除学生', 3, 'student:delete', 3),
(2, '导出学生', 3, 'student:export', 4),
(2, '导入学生', 3, 'student:import', 5),
-- 用户管理按钮 (parent=3)
(3, '新增用户', 3, 'system:user:add', 1),
(3, '编辑用户', 3, 'system:user:edit', 2),
(3, '删除用户', 3, 'system:user:delete', 3),
(3, '重置密码', 3, 'system:user:resetPwd', 4),
(3, '分配角色', 3, 'system:user:assignRole', 5),
-- 角色管理按钮 (parent=5)
(5, '新增角色', 3, 'system:role:add', 1),
(5, '编辑角色', 3, 'system:role:edit', 2),
(5, '删除角色', 3, 'system:role:delete', 3),
(5, '分配菜单', 3, 'system:role:assignMenu', 4),
-- 菜单管理按钮 (parent=6)
(6, '新增菜单', 3, 'system:menu:add', 1),
(6, '编辑菜单', 3, 'system:menu:edit', 2),
(6, '删除菜单', 3, 'system:menu:delete', 3),
-- 字典管理按钮 (parent=7)
(7, '新增字典', 3, 'system:dict:add', 1),
(7, '编辑字典', 3, 'system:dict:edit', 2),
(7, '删除字典', 3, 'system:dict:delete', 3);

-- 管理员关联角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 管理员角色关联所有菜单（目录 + 页面 + 按钮）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8),
(1, 9), (1, 10), (1, 11), (1, 12), (1, 13),
(1, 14), (1, 15), (1, 16), (1, 17), (1, 18),
(1, 19), (1, 20), (1, 21), (1, 22),
(1, 23), (1, 24), (1, 25),
(1, 26), (1, 27), (1, 28);

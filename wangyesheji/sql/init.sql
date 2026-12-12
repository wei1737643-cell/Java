-- ====================================================================
-- 天津理工大学中环信息学院实验室设备资产与借用管理系统 - 数据库初始化脚本
-- 数据库: lab_asset_management
-- MySQL 版本: 8.x
-- 字符集: utf8mb4 / 排序规则: utf8mb4_unicode_ci
-- ====================================================================

-- 1. 创建并切换数据库
CREATE DATABASE IF NOT EXISTS `lab_asset_management` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `lab_asset_management`;

-- 禁用外键检查以便干净重建
SET FOREIGN_KEY_CHECKS = 0;

-- 2. 清理历史表结构
DROP TABLE IF EXISTS `equipment_borrow_record`;
DROP TABLE IF EXISTS `lab_equipment`;
DROP TABLE IF EXISTS `lab_room`;
DROP TABLE IF EXISTS `sys_user`;

SET FOREIGN_KEY_CHECKS = 1;

-- ====================================================================
-- 3. 系统用户表: sys_user
-- ====================================================================
CREATE TABLE `sys_user` (
  `user_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '登录账号(学号/工号/管理账号)',
  `password_hash` VARCHAR(100) NOT NULL COMMENT 'BCrypt加密密码哈希',
  `real_name` VARCHAR(50) NOT NULL COMMENT '用户真实姓名',
  `role` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN(管理员), USER(普通师生)',
  `user_type` VARCHAR(20) NOT NULL DEFAULT 'STUDENT' COMMENT '用户类型: ADMIN(管理员), TEACHER(教师), STUDENT(学生)',
  `enabled` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '账号状态: 1-启用, 0-禁用',
  `is_demo` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否演示账号: 1-是, 0-否',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_user_role` (`role`),
  KEY `idx_user_type` (`user_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户账号表';

-- ====================================================================
-- 4. 实验室基础表: lab_room
-- ====================================================================
CREATE TABLE `lab_room` (
  `lab_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '实验室主键ID',
  `lab_name` VARCHAR(100) NOT NULL COMMENT '实验室名称',
  `building_name` VARCHAR(50) NOT NULL COMMENT '所属楼栋',
  `room_no` VARCHAR(20) NOT NULL COMMENT '房间号',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '实验室职能/说明',
  `enabled` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用: 1-启用, 0-停用',
  `is_demo` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否演示数据: 1-是, 0-否(三间基础实验室为0)',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`lab_id`),
  UNIQUE KEY `uk_building_room` (`building_name`, `room_no`),
  KEY `idx_lab_enabled` (`enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='实验室空间与名录表';

-- ====================================================================
-- 5. 设备资产表: lab_equipment
-- ====================================================================
CREATE TABLE `lab_equipment` (
  `eq_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '设备主键ID',
  `asset_code` VARCHAR(50) NOT NULL COMMENT '资产编号(唯一标识)',
  `eq_name` VARCHAR(100) NOT NULL COMMENT '设备名称',
  `lab_id` BIGINT NOT NULL COMMENT '所属实验室ID',
  `category` VARCHAR(50) NOT NULL COMMENT '设备类别(计算机硬件/实验仪器/网络设备/机械加工/自动化控制等)',
  `model_spec` VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '设备状态: 0-空闲, 1-借出, 2-维修中',
  `keeper` VARCHAR(50) DEFAULT NULL COMMENT '负责人(涉及教师统一显示为姓+老师)',
  `buy_date` DATE DEFAULT NULL COMMENT '购置日期',
  `description` TEXT DEFAULT NULL COMMENT '设备技术参数及说明',
  `is_demo` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否为演示设备: 1-是, 0-否',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑归档/删除标记: 1-已归档, 0-正常在库',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '录入时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`eq_id`),
  UNIQUE KEY `uk_asset_code` (`asset_code`),
  KEY `idx_eq_lab` (`lab_id`),
  KEY `idx_eq_status` (`status`),
  KEY `idx_eq_category` (`category`),
  KEY `idx_eq_deleted` (`is_deleted`),
  CONSTRAINT `fk_equipment_lab` FOREIGN KEY (`lab_id`) REFERENCES `lab_room` (`lab_id`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='实验室设备资产表';

-- ====================================================================
-- 6. 设备借用归还记录表: equipment_borrow_record
-- ====================================================================
CREATE TABLE `equipment_borrow_record` (
  `record_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '借用记录主键ID',
  `eq_id` BIGINT NOT NULL COMMENT '借用设备ID',
  `user_id` BIGINT NOT NULL COMMENT '借用人用户ID',
  `borrow_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '借出时间',
  `expected_return_time` DATETIME DEFAULT NULL COMMENT '预计归还时间',
  `actual_return_time` DATETIME DEFAULT NULL COMMENT '实际归还时间',
  `borrow_reason` VARCHAR(255) NOT NULL COMMENT '借用用途与实验课程',
  `record_status` VARCHAR(20) NOT NULL DEFAULT 'BORROWING' COMMENT '记录状态: BORROWING(借用中), RETURNED(已归还)',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注说明',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`record_id`),
  KEY `idx_br_eq` (`eq_id`),
  KEY `idx_br_user` (`user_id`),
  KEY `idx_br_status` (`record_status`),
  CONSTRAINT `fk_record_equipment` FOREIGN KEY (`eq_id`) REFERENCES `lab_equipment` (`eq_id`) ON UPDATE CASCADE,
  CONSTRAINT `fk_record_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备借用归还流水记录表';

-- ====================================================================
-- 7. 初始基础数据与演示数据
-- ====================================================================

-- 7.1 初始化系统账号
-- admin / admin123  (BCrypt: $2a$10$JlcCM9BowrfnxS2shTi72eTIasG98SAp0D98Hg3KpSfakxhNbosb2)
-- teacher01 / 123456 (BCrypt: $2a$10$f8QtrJizZRM9lyPQVpyBLuzcXJEjIsI.saq8Vhek1HR981m31P8BO)
-- teacher02 / 123456 (BCrypt: $2a$10$f8QtrJizZRM9lyPQVpyBLuzcXJEjIsI.saq8Vhek1HR981m31P8BO)
-- 23040201 / 123456  (BCrypt: $2a$10$f8QtrJizZRM9lyPQVpyBLuzcXJEjIsI.saq8Vhek1HR981m31P8BO)
-- 23040202 / 123456  (BCrypt: $2a$10$f8QtrJizZRM9lyPQVpyBLuzcXJEjIsI.saq8Vhek1HR981m31P8BO)
INSERT INTO `sys_user` (`user_id`, `username`, `password_hash`, `real_name`, `role`, `user_type`, `enabled`, `is_demo`) VALUES
(1, 'admin', '$2a$10$JlcCM9BowrfnxS2shTi72eTIasG98SAp0D98Hg3KpSfakxhNbosb2', '系统管理员', 'ADMIN', 'ADMIN', 1, 0),
(2, 'teacher01', '$2a$10$f8QtrJizZRM9lyPQVpyBLuzcXJEjIsI.saq8Vhek1HR981m31P8BO', '张建国', 'USER', 'TEACHER', 1, 1),
(3, 'teacher02', '$2a$10$f8QtrJizZRM9lyPQVpyBLuzcXJEjIsI.saq8Vhek1HR981m31P8BO', '欧阳晓华', 'USER', 'TEACHER', 1, 1),
(4, '23040201', '$2a$10$f8QtrJizZRM9lyPQVpyBLuzcXJEjIsI.saq8Vhek1HR981m31P8BO', '陈大明', 'USER', 'STUDENT', 1, 1),
(5, '23040202', '$2a$10$f8QtrJizZRM9lyPQVpyBLuzcXJEjIsI.saq8Vhek1HR981m31P8BO', '李小舟', 'USER', 'STUDENT', 1, 1);

-- 7.2 初始化三间真实实验室 (is_demo=0, 严格按照规范楼栋和房间号)
INSERT INTO `lab_room` (`lab_id`, `lab_name`, `building_name`, `room_no`, `description`, `enabled`, `is_demo`) VALUES
(1, '计算机工程学院实验室', '二号教学楼', '2307', '主要承担软件开发、数据库实训、计算机网络及嵌入式软硬件综合实训课程。', 1, 0),
(2, '机械系实验室', '二号教学楼', '2111', '主要承担机械设计制造、数控编程、机械原理测绘及机电一体化实验教学。', 1, 0),
(3, '自动化实验室', '二号教学楼', '2518', '主要承担自动控制原理、PLC控制系统、传感器检测技术及工业机器人教学实训。', 1, 0);

-- 7.3 初始化演示设备资产清单 (is_demo=1, 明确标注为演示资产)
-- 设备状态: 0-空闲, 1-借出, 2-维修中
INSERT INTO `lab_equipment` (`eq_id`, `asset_code`, `eq_name`, `lab_id`, `category`, `model_spec`, `status`, `keeper`, `buy_date`, `description`, `is_demo`, `is_deleted`) VALUES
(1, 'DEMO-COM-001', '高性能图形图形工作站', 1, '计算机硬件', 'Dell Precision 3660 / i7-13700 / 32G / RTX4000', 0, '李国栋', '2023-09-15', '用于计算机工程学院大数据与图形图像处理课程实验。[演示设备]', 1, 0),
(2, 'DEMO-COM-002', '千兆三层可网管交换机', 1, '网络设备', 'Huawei CloudEngine S5735-L24T4X-A1', 1, '张建国', '2022-10-20', '网络工程拓扑互联与路由配置实验专用。[演示设备]', 1, 0),
(3, 'DEMO-COM-003', 'ARM嵌入式系统开发板套件', 1, '实验仪器', 'STM32F429-Discovery + 7寸电容屏', 0, '欧阳晓华', '2023-03-12', '物联网与嵌入式操作系统Linux/RTOS实训套件。[演示设备]', 1, 0),
(4, 'DEMO-COM-004', '数字示波器 100MHz 双通道', 1, '实验仪器', 'RIGOL DS1102Z-E 100MHz 1GSa/s', 2, '王建华', '2021-11-05', '数字电路时序测量，当前探头接口接触不良检修中。[演示设备]', 1, 0),
(5, 'DEMO-MEC-001', '高精度台式数控测绘显微镜', 2, '机械加工', 'Mitutoyo MF-A1010D', 0, '赵振海', '2022-04-18', '机械零件表面粗糙度与微观几何参数测绘。[演示设备]', 1, 0),
(6, 'DEMO-MEC-002', '便携式数字硬度计', 2, '机械加工', 'TH140 里氏硬度计', 0, '赵振海', '2023-05-10', '金属热处理工艺实验与材料强度无损检测。[演示设备]', 1, 0),
(7, 'DEMO-AUT-001', '模块化可编程控制器PLC实训台', 3, '自动化控制', 'Siemens S7-1200 CPU1214C + KTP700触摸屏', 0, '钱学明', '2022-09-01', '工业自动化控制逻辑编程及组态仿真调试。[演示设备]', 1, 0),
(8, 'DEMO-AUT-002', '多自由度教学工业机器人操作臂', 3, '自动化控制', 'Dobot Magician 桌面4轴机械臂实训版', 0, '孙维民', '2023-11-20', '机器人示教编程、机器视觉抓取与轨迹规划。[演示设备]', 1, 0),
(9, 'DEMO-AUT-003', '过程控制温度液位PID调节实验箱', 3, '自动化控制', 'TH-PCS01 过程控制综合实验系统', 2, '钱学明', '2021-06-15', '循环水泵及加热管PID闭环控制，水流传感器校验中。[演示设备]', 1, 0);

-- 7.4 初始化借用记录
-- 记录1: 陈大明 (user_id=4) 借用 DEMO-COM-002 (eq_id=2)，当前正在借用中
INSERT INTO `equipment_borrow_record` (`record_id`, `eq_id`, `user_id`, `borrow_time`, `expected_return_time`, `actual_return_time`, `borrow_reason`, `record_status`, `remark`) VALUES
(1, 2, 4, '2026-10-25 09:30:00', '2026-11-05 18:00:00', NULL, '计算机网络综合课程设计VLAN划分与动态路由实验', 'BORROWING', '已领用配套串口调试线一条');

-- 记录2: 陈大明 (user_id=4) 曾借用 DEMO-AUT-001 (eq_id=7)，已按期归还
INSERT INTO `equipment_borrow_record` (`record_id`, `eq_id`, `user_id`, `borrow_time`, `expected_return_time`, `actual_return_time`, `borrow_reason`, `record_status`, `remark`) VALUES
(2, 7, 4, '2026-10-10 14:00:00', '2026-10-15 17:00:00', '2026-10-15 16:20:15', '自动化PLC梯形图控制交通灯综合实验', 'RETURNED', '设备各输入输出端子完好，已验收归还');

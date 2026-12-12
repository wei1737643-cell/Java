package com.example.labequipment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.labequipment.dto.DashboardStatsDTO;
import com.example.labequipment.entity.EquipmentBorrowRecord;

import java.time.LocalDateTime;

public interface BorrowRecordService extends IService<EquipmentBorrowRecord> {

    /**
     * 查询指定用户本人的借用记录列表 (分页)
     */
    IPage<EquipmentBorrowRecord> queryUserRecordsPage(Long userId, int pageNum, int pageSize);

    /**
     * 管理员查询全校所有借用流水记录 (分页与条件检索)
     */
    IPage<EquipmentBorrowRecord> queryAllRecordsPage(int pageNum, int pageSize, String keyword, String status);

    /**
     * 借用设备 (执行核心事务: 校验状态 -> 状态流转为借出 -> 创建借用流水)
     */
    Long borrowEquipment(Long eqId, Long userId, String reason, LocalDateTime expectedReturn);

    /**
     * 归还设备 (执行核心事务: 校验借用关系与状态 -> 状态更新为已归还 -> 设备恢复空闲)
     */
    void returnEquipment(Long recordId, Long userId, boolean isAdmin);

    /**
     * 获取工作台综合统计指标数据 (全动态读取自 MySQL)
     */
    DashboardStatsDTO getDashboardStats(Long currentUserId, boolean isAdmin);
}

package com.example.labequipment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.labequipment.config.BusinessException;
import com.example.labequipment.dto.DashboardStatsDTO;
import com.example.labequipment.entity.EquipmentBorrowRecord;
import com.example.labequipment.entity.LabEquipment;
import com.example.labequipment.entity.LabRoom;
import com.example.labequipment.mapper.EquipmentBorrowRecordMapper;
import com.example.labequipment.mapper.LabEquipmentMapper;
import com.example.labequipment.mapper.LabRoomMapper;
import com.example.labequipment.service.BorrowRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class BorrowRecordServiceImpl extends ServiceImpl<EquipmentBorrowRecordMapper, EquipmentBorrowRecord> implements BorrowRecordService {

    @Autowired
    private LabEquipmentMapper equipmentMapper;

    @Autowired
    private LabRoomMapper roomMapper;

    @Override
    public IPage<EquipmentBorrowRecord> queryUserRecordsPage(Long userId, int pageNum, int pageSize) {
        Page<EquipmentBorrowRecord> page = new Page<>(pageNum, pageSize);
        QueryWrapper<EquipmentBorrowRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("b.user_id", userId)
                    .orderByDesc("b.created_at");
        return baseMapper.selectRecordPage(page, queryWrapper);
    }

    @Override
    public IPage<EquipmentBorrowRecord> queryAllRecordsPage(int pageNum, int pageSize, String keyword, String status) {
        Page<EquipmentBorrowRecord> page = new Page<>(pageNum, pageSize);
        QueryWrapper<EquipmentBorrowRecord> queryWrapper = new QueryWrapper<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.and(w -> w.like("e.eq_name", keyword.trim())
                                   .or().like("e.asset_code", keyword.trim())
                                   .or().like("u.real_name", keyword.trim())
                                   .or().like("u.username", keyword.trim()));
        }
        if (status != null && !status.trim().isEmpty()) {
            queryWrapper.eq("b.record_status", status.trim());
        }

        queryWrapper.orderByDesc("b.created_at");
        return baseMapper.selectRecordPage(page, queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long borrowEquipment(Long eqId, Long userId, String reason, LocalDateTime expectedReturn) {
        if (eqId == null) {
            throw new BusinessException("请选择要借用的设备", "/equipment/list");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new BusinessException("借用用途与实验课程不能为空，请详细说明", "/equipment/detail/" + eqId);
        }

        // 1. 检查设备是否存在且在库
        LabEquipment eq = equipmentMapper.selectById(eqId);
        if (eq == null || (eq.getIsDeleted() != null && eq.getIsDeleted() == 1)) {
            throw new BusinessException("借用失败：该设备不存在或已被归档移除！", "/equipment/list");
        }

        // 2. 状态严格校验
        if (eq.getStatus() == 1) {
            throw new BusinessException("借用失败：该设备已被其他师生借出，暂不可重复借用！", "/equipment/detail/" + eqId);
        }
        if (eq.getStatus() == 2) {
            throw new BusinessException("借用失败：该设备当前正在【维修中】，暂不对外借出！", "/equipment/detail/" + eqId);
        }

        // 3. 校验所属实验室是否有效
        LabRoom room = roomMapper.selectById(eq.getLabId());
        if (room == null || room.getEnabled() == 0) {
            throw new BusinessException("借用失败：设备所属实验室已停用！", "/equipment/detail/" + eqId);
        }

        // 4. 更新设备状态为借出 (status = 1)
        eq.setStatus(1);
        equipmentMapper.updateById(eq);

        // 5. 生成借用流水记录
        EquipmentBorrowRecord record = new EquipmentBorrowRecord();
        record.setEqId(eqId);
        record.setUserId(userId);
        record.setBorrowTime(LocalDateTime.now());
        record.setExpectedReturnTime(expectedReturn);
        record.setBorrowReason(reason.trim());
        record.setRecordStatus("BORROWING");

        baseMapper.insert(record);
        return record.getRecordId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnEquipment(Long recordId, Long userId, boolean isAdmin) {
        if (recordId == null) {
            throw new BusinessException("借用记录ID不能为空");
        }

        // 1. 获取借用记录
        EquipmentBorrowRecord record = baseMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("未找到对应的借用记录！", "/borrow/my-records");
        }

        // 2. 状态幂等检查
        if ("RETURNED".equalsIgnoreCase(record.getRecordStatus())) {
            throw new BusinessException("该借用记录已处理归还，请勿重复操作！", "/borrow/my-records");
        }

        // 3. 权限安全检查：非管理员只能归还本人名下的记录
        if (!isAdmin && !record.getUserId().equals(userId)) {
            throw new BusinessException("安全拦截：您无权归还其他用户的借用记录！", "/borrow/my-records");
        }

        // 4. 更新记录状态为已归还
        record.setRecordStatus("RETURNED");
        record.setActualReturnTime(LocalDateTime.now());
        baseMapper.updateById(record);

        // 5. 恢复设备状态为空闲 (status = 0)
        LabEquipment eq = equipmentMapper.selectById(record.getEqId());
        if (eq != null) {
            eq.setStatus(0);
            equipmentMapper.updateById(eq);
        }
    }

    @Override
    public DashboardStatsDTO getDashboardStats(Long currentUserId, boolean isAdmin) {
        DashboardStatsDTO dto = new DashboardStatsDTO();

        // 1. 设备总数 (未删除)
        LambdaQueryWrapper<LabEquipment> totalEqWrapper = new LambdaQueryWrapper<>();
        totalEqWrapper.eq(LabEquipment::getIsDeleted, 0);
        dto.setTotalEquipment(equipmentMapper.selectCount(totalEqWrapper));

        // 2. 空闲设备数
        LambdaQueryWrapper<LabEquipment> availableWrapper = new LambdaQueryWrapper<>();
        availableWrapper.eq(LabEquipment::getIsDeleted, 0).eq(LabEquipment::getStatus, 0);
        dto.setAvailableEquipment(equipmentMapper.selectCount(availableWrapper));

        // 3. 借出设备数
        LambdaQueryWrapper<LabEquipment> borrowedWrapper = new LambdaQueryWrapper<>();
        borrowedWrapper.eq(LabEquipment::getIsDeleted, 0).eq(LabEquipment::getStatus, 1);
        dto.setBorrowedEquipment(equipmentMapper.selectCount(borrowedWrapper));

        // 4. 维修中设备数
        LambdaQueryWrapper<LabEquipment> repairWrapper = new LambdaQueryWrapper<>();
        repairWrapper.eq(LabEquipment::getIsDeleted, 0).eq(LabEquipment::getStatus, 2);
        dto.setRepairingEquipment(equipmentMapper.selectCount(repairWrapper));

        // 5. 启用实验室总数
        LambdaQueryWrapper<LabRoom> labWrapper = new LambdaQueryWrapper<>();
        labWrapper.eq(LabRoom::getEnabled, 1);
        dto.setTotalLabs(roomMapper.selectCount(labWrapper));

        // 6. 当前用户个人借用数据
        if (currentUserId != null) {
            LambdaQueryWrapper<EquipmentBorrowRecord> myBorrowingWrapper = new LambdaQueryWrapper<>();
            myBorrowingWrapper.eq(EquipmentBorrowRecord::getUserId, currentUserId)
                              .eq(EquipmentBorrowRecord::getRecordStatus, "BORROWING");
            dto.setMyBorrowingCount(count(myBorrowingWrapper));

            LambdaQueryWrapper<EquipmentBorrowRecord> myTotalWrapper = new LambdaQueryWrapper<>();
            myTotalWrapper.eq(EquipmentBorrowRecord::getUserId, currentUserId);
            dto.setMyTotalBorrowCount(count(myTotalWrapper));
        }

        // 7. 最近借用记录 (取最近 5 条)
        Page<EquipmentBorrowRecord> top5Page = new Page<>(1, 5);
        QueryWrapper<EquipmentBorrowRecord> recentWrapper = new QueryWrapper<>();
        if (!isAdmin && currentUserId != null) {
            recentWrapper.eq("b.user_id", currentUserId);
        }
        recentWrapper.orderByDesc("b.created_at");
        IPage<EquipmentBorrowRecord> recentRecords = baseMapper.selectRecordPage(top5Page, recentWrapper);
        dto.setRecentBorrows(recentRecords.getRecords());

        // 8. 实验室设备分布统计
        List<LabRoom> rooms = roomMapper.selectList(new LambdaQueryWrapper<LabRoom>().eq(LabRoom::getEnabled, 1));
        List<DashboardStatsDTO.LabStatItem> labStats = new ArrayList<>();
        for (LabRoom r : rooms) {
            LambdaQueryWrapper<LabEquipment> eqInLab = new LambdaQueryWrapper<>();
            eqInLab.eq(LabEquipment::getLabId, r.getLabId()).eq(LabEquipment::getIsDeleted, 0);
            long countTotal = equipmentMapper.selectCount(eqInLab);

            LambdaQueryWrapper<LabEquipment> eqAvailableInLab = new LambdaQueryWrapper<>();
            eqAvailableInLab.eq(LabEquipment::getLabId, r.getLabId())
                            .eq(LabEquipment::getIsDeleted, 0)
                            .eq(LabEquipment::getStatus, 0);
            long countAvailable = equipmentMapper.selectCount(eqAvailableInLab);

            labStats.add(new DashboardStatsDTO.LabStatItem(
                    r.getLabId(),
                    r.getLabName(),
                    r.getFullLocation(),
                    countTotal,
                    countAvailable
            ));
        }
        dto.setLabStats(labStats);

        return dto;
    }
}

package com.example.labequipment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.labequipment.config.BusinessException;
import com.example.labequipment.entity.LabEquipment;
import com.example.labequipment.entity.LabRoom;
import com.example.labequipment.form.LabRoomForm;
import com.example.labequipment.mapper.LabEquipmentMapper;
import com.example.labequipment.mapper.LabRoomMapper;
import com.example.labequipment.service.LabRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LabRoomServiceImpl extends ServiceImpl<LabRoomMapper, LabRoom> implements LabRoomService {

    @Autowired
    private LabEquipmentMapper equipmentMapper;

    @Override
    public List<LabRoom> listAllRooms() {
        LambdaQueryWrapper<LabRoom> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(LabRoom::getLabId);
        return list(wrapper);
    }

    @Override
    public List<LabRoom> listEnabledRooms() {
        LambdaQueryWrapper<LabRoom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LabRoom::getEnabled, 1)
               .orderByAsc(LabRoom::getLabId);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRoom(LabRoomForm form) {
        // 检查楼栋和房间号是否已存在
        LambdaQueryWrapper<LabRoom> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(LabRoom::getBuildingName, form.getBuildingName().trim())
                    .eq(LabRoom::getRoomNo, form.getRoomNo().trim());
        if (count(checkWrapper) > 0) {
            throw new BusinessException("该楼栋与房间号（" + form.getBuildingName() + " " + form.getRoomNo() + "）已存在，不能重复添加", "/laboratory/list");
        }

        LabRoom room = new LabRoom();
        room.setLabName(form.getLabName().trim());
        room.setBuildingName(form.getBuildingName().trim());
        room.setRoomNo(form.getRoomNo().trim());
        room.setDescription(form.getDescription());
        room.setEnabled(form.getEnabled() != null ? form.getEnabled() : 1);
        room.setIsDemo(1); // 演示新增的实验室标记为演示数据，保留初始3间正式实验室
        save(room);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRoom(LabRoomForm form) {
        if (form.getLabId() == null) {
            throw new BusinessException("实验室ID不能为空");
        }
        LabRoom existing = getById(form.getLabId());
        if (existing == null) {
            throw new BusinessException("未找到待修改的实验室信息");
        }

        // 检查同一楼栋和房间号是否有其他实验室占用
        LambdaQueryWrapper<LabRoom> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(LabRoom::getBuildingName, form.getBuildingName().trim())
                    .eq(LabRoom::getRoomNo, form.getRoomNo().trim())
                    .ne(LabRoom::getLabId, form.getLabId());
        if (count(checkWrapper) > 0) {
            throw new BusinessException("该楼栋与房间号已被其他实验室使用，请核对后修改", "/laboratory/list");
        }

        existing.setLabName(form.getLabName().trim());
        existing.setBuildingName(form.getBuildingName().trim());
        existing.setRoomNo(form.getRoomNo().trim());
        existing.setDescription(form.getDescription());
        if (form.getEnabled() != null) {
            existing.setEnabled(form.getEnabled());
        }
        updateById(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long labId) {
        LabRoom room = getById(labId);
        if (room == null) {
            throw new BusinessException("实验室不存在");
        }
        int newStatus = (room.getEnabled() != null && room.getEnabled() == 1) ? 0 : 1;
        // 如果是要停用实验室，必须检查该实验室下是否有尚未归档的设备
        if (newStatus == 0) {
            LambdaQueryWrapper<LabEquipment> eqWrapper = new LambdaQueryWrapper<>();
            eqWrapper.eq(LabEquipment::getLabId, labId)
                     .eq(LabEquipment::getIsDeleted, 0);
            long eqCount = equipmentMapper.selectCount(eqWrapper);
            if (eqCount > 0) {
                throw new BusinessException("该实验室名下仍有 " + eqCount + " 台在库设备，不能直接停用！请先将设备移机或归档。", "/laboratory/list");
            }
        }
        room.setEnabled(newStatus);
        updateById(room);
    }
}

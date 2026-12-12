package com.example.labequipment.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.labequipment.entity.LabRoom;
import com.example.labequipment.form.LabRoomForm;

import java.util.List;

public interface LabRoomService extends IService<LabRoom> {

    /**
     * 查询所有实验室名录 (包括已停用，供管理员维护)
     */
    List<LabRoom> listAllRooms();

    /**
     * 查询所有已启用的实验室名录 (供设备录入和筛选)
     */
    List<LabRoom> listEnabledRooms();

    /**
     * 新增实验室
     */
    void saveRoom(LabRoomForm form);

    /**
     * 编辑实验室
     */
    void updateRoom(LabRoomForm form);

    /**
     * 启用/停用实验室
     */
    void toggleStatus(Long labId);
}

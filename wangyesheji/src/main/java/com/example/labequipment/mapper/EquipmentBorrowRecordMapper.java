package com.example.labequipment.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.example.labequipment.entity.EquipmentBorrowRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface EquipmentBorrowRecordMapper extends BaseMapper<EquipmentBorrowRecord> {

    /**
     * 联表分页查询借用流水记录(包含设备信息、实验室位置、借用人姓名)
     */
    @Select("<script>" +
            "SELECT b.*, e.asset_code, e.eq_name, e.category, " +
            "r.lab_name, r.building_name, r.room_no, " +
            "u.username, u.real_name, u.user_type " +
            "FROM equipment_borrow_record b " +
            "LEFT JOIN lab_equipment e ON b.eq_id = e.eq_id " +
            "LEFT JOIN lab_room r ON e.lab_id = r.lab_id " +
            "LEFT JOIN sys_user u ON b.user_id = u.user_id " +
            "${ew.customSqlSegment}" +
            "</script>")
    IPage<EquipmentBorrowRecord> selectRecordPage(IPage<EquipmentBorrowRecord> page, @Param(Constants.WRAPPER) Wrapper<EquipmentBorrowRecord> queryWrapper);

    /**
     * 查询单条借用流水记录详细信息
     */
    @Select("SELECT b.*, e.asset_code, e.eq_name, e.category, " +
            "r.lab_name, r.building_name, r.room_no, " +
            "u.username, u.real_name, u.user_type " +
            "FROM equipment_borrow_record b " +
            "LEFT JOIN lab_equipment e ON b.eq_id = e.eq_id " +
            "LEFT JOIN lab_room r ON e.lab_id = r.lab_id " +
            "LEFT JOIN sys_user u ON b.user_id = u.user_id " +
            "WHERE b.record_id = #{recordId}")
    EquipmentBorrowRecord selectRecordDetailById(@Param("recordId") Long recordId);
}

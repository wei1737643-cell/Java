package com.example.labequipment.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.example.labequipment.entity.LabEquipment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface LabEquipmentMapper extends BaseMapper<LabEquipment> {

    /**
     * 联表分页查询设备列表(包含实验室及楼栋房间号)
     */
    @Select("<script>" +
            "SELECT e.*, r.lab_name, r.building_name, r.room_no " +
            "FROM lab_equipment e " +
            "LEFT JOIN lab_room r ON e.lab_id = r.lab_id " +
            "${ew.customSqlSegment}" +
            "</script>")
    IPage<LabEquipment> selectEquipmentPage(IPage<LabEquipment> page, @Param(Constants.WRAPPER) Wrapper<LabEquipment> queryWrapper);

    /**
     * 联表查询单个设备详情
     */
    @Select("SELECT e.*, r.lab_name, r.building_name, r.room_no " +
            "FROM lab_equipment e " +
            "LEFT JOIN lab_room r ON e.lab_id = r.lab_id " +
            "WHERE e.eq_id = #{eqId} AND e.is_deleted = 0")
    LabEquipment selectEquipmentDetailById(@Param("eqId") Long eqId);
}

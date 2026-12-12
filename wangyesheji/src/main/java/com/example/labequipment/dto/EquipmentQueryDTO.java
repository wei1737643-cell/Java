package com.example.labequipment.dto;

import java.io.Serializable;

/**
 * 设备多条件组合查询参数 DTO
 */
public class EquipmentQueryDTO implements Serializable {

    private String keyword;     // 设备名称模糊查询
    private Long labId;         // 所属实验室ID筛选
    private Integer status;     // 设备状态筛选(0:空闲, 1:借出, 2:维修中)
    private String category;    // 设备类别筛选
    private String assetCode;   // 资产编号精确查询
    private Integer pageNum = 1;// 当前页码(从1开始)
    private Integer pageSize = 8;// 每页条数

    public EquipmentQueryDTO() {
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword != null && !keyword.trim().isEmpty() ? keyword.trim() : null;
    }

    public Long getLabId() {
        return labId;
    }

    public void setLabId(Long labId) {
        this.labId = labId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category != null && !category.trim().isEmpty() ? category.trim() : null;
    }

    public String getAssetCode() {
        return assetCode;
    }

    public void setAssetCode(String assetCode) {
        this.assetCode = assetCode != null && !assetCode.trim().isEmpty() ? assetCode.trim() : null;
    }

    public Integer getPageNum() {
        return pageNum != null && pageNum > 0 ? pageNum : 1;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum != null && pageNum > 0 ? pageNum : 1;
    }

    public Integer getPageSize() {
        return pageSize != null && pageSize > 0 ? pageSize : 8;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize != null && pageSize > 0 ? pageSize : 8;
    }
}

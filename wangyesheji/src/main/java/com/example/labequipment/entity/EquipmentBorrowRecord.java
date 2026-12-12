package com.example.labequipment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 设备借用归还流水记录实体
 */
@TableName("equipment_borrow_record")
public class EquipmentBorrowRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long recordId;

    private Long eqId;

    private Long userId;

    private LocalDateTime borrowTime;

    private LocalDateTime expectedReturnTime;

    private LocalDateTime actualReturnTime;

    private String borrowReason;

    /**
     * BORROWING: 借用中, RETURNED: 已归还
     */
    private String recordStatus;

    private String remark;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // 关联设备和用户信息展示字段
    @TableField(exist = false)
    private String assetCode;

    @TableField(exist = false)
    private String eqName;

    @TableField(exist = false)
    private String category;

    @TableField(exist = false)
    private String labName;

    @TableField(exist = false)
    private String buildingName;

    @TableField(exist = false)
    private String roomNo;

    @TableField(exist = false)
    private String username;

    @TableField(exist = false)
    private String realName;

    @TableField(exist = false)
    private String userType;

    public EquipmentBorrowRecord() {
    }

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public Long getEqId() {
        return eqId;
    }

    public void setEqId(Long eqId) {
        this.eqId = eqId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getBorrowTime() {
        return borrowTime;
    }

    public void setBorrowTime(LocalDateTime borrowTime) {
        this.borrowTime = borrowTime;
    }

    public LocalDateTime getExpectedReturnTime() {
        return expectedReturnTime;
    }

    public void setExpectedReturnTime(LocalDateTime expectedReturnTime) {
        this.expectedReturnTime = expectedReturnTime;
    }

    public LocalDateTime getActualReturnTime() {
        return actualReturnTime;
    }

    public void setActualReturnTime(LocalDateTime actualReturnTime) {
        this.actualReturnTime = actualReturnTime;
    }

    public String getBorrowReason() {
        return borrowReason;
    }

    public void setBorrowReason(String borrowReason) {
        this.borrowReason = borrowReason;
    }

    public String getRecordStatus() {
        return recordStatus;
    }

    public void setRecordStatus(String recordStatus) {
        this.recordStatus = recordStatus;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getAssetCode() {
        return assetCode;
    }

    public void setAssetCode(String assetCode) {
        this.assetCode = assetCode;
    }

    public String getEqName() {
        return eqName;
    }

    public void setEqName(String eqName) {
        this.eqName = eqName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLabName() {
        return labName;
    }

    public void setLabName(String labName) {
        this.labName = labName;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }

    public String getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(String roomNo) {
        this.roomNo = roomNo;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public boolean isBorrowing() {
        return "BORROWING".equalsIgnoreCase(this.recordStatus);
    }

    public String getStatusText() {
        if ("BORROWING".equalsIgnoreCase(recordStatus)) {
            return "借用中";
        } else if ("RETURNED".equalsIgnoreCase(recordStatus)) {
            return "已归还";
        }
        return recordStatus != null ? recordStatus : "未知";
    }

    public String getStatusBadgeClass() {
        if ("BORROWING".equalsIgnoreCase(recordStatus)) {
            return "badge badge-status-borrowed";
        } else if ("RETURNED".equalsIgnoreCase(recordStatus)) {
            return "badge badge-status-available";
        }
        return "badge bg-secondary";
    }
}

package com.example.labequipment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.labequipment.config.BusinessException;
import com.example.labequipment.dto.DashboardStatsDTO;
import com.example.labequipment.dto.EquipmentQueryDTO;
import com.example.labequipment.entity.EquipmentBorrowRecord;
import com.example.labequipment.entity.LabEquipment;
import com.example.labequipment.entity.LabRoom;
import com.example.labequipment.entity.SysUser;
import com.example.labequipment.form.EquipmentForm;
import com.example.labequipment.service.BorrowRecordService;
import com.example.labequipment.service.LabEquipmentService;
import com.example.labequipment.service.LabRoomService;
import com.example.labequipment.service.UserService;
import com.example.labequipment.util.TeacherNameUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest
public class LabEquipmentApplicationTests {

    @Autowired
    private UserService userService;

    @Autowired
    private LabRoomService labRoomService;

    @Autowired
    private LabEquipmentService equipmentService;

    @Autowired
    private BorrowRecordService borrowRecordService;

    /**
     * 1. 验证三间正式基础实验室数据是否严格对应
     */
    @Test
    public void testOfficialLabsInitialization() {
        List<LabRoom> rooms = labRoomService.listAllRooms();
        Assertions.assertTrue(rooms.size() >= 3, "基础实验室数量必须不少于3间");

        LabRoom lab1 = rooms.stream().filter(r -> r.getLabId() == 1).findFirst().orElse(null);
        Assertions.assertNotNull(lab1);
        Assertions.assertEquals("计算机工程学院实验室", lab1.getLabName());
        Assertions.assertEquals("二号教学楼", lab1.getBuildingName());
        Assertions.assertEquals("2307", lab1.getRoomNo());
        Assertions.assertEquals(0, lab1.getIsDemo(), "三间实验室均须为正式基础数据(is_demo=0)");

        LabRoom lab2 = rooms.stream().filter(r -> r.getLabId() == 2).findFirst().orElse(null);
        Assertions.assertNotNull(lab2);
        Assertions.assertEquals("机械系实验室", lab2.getLabName());
        Assertions.assertEquals("二号教学楼", lab2.getBuildingName());
        Assertions.assertEquals("2111", lab2.getRoomNo());

        LabRoom lab3 = rooms.stream().filter(r -> r.getLabId() == 3).findFirst().orElse(null);
        Assertions.assertNotNull(lab3);
        Assertions.assertEquals("自动化实验室", lab3.getLabName());
        Assertions.assertEquals("二号教学楼", lab3.getBuildingName());
        Assertions.assertEquals("2518", lab3.getRoomNo());
    }

    /**
     * 2. 验证账号登录认证与密码比对 (BCrypt)
     */
    @Test
    public void testUserAuthentication() {
        // 正确密码登录
        SysUser admin = userService.login("admin", "admin123");
        Assertions.assertNotNull(admin);
        Assertions.assertEquals("ADMIN", admin.getRole());

        SysUser teacher = userService.login("teacher01", "123456");
        Assertions.assertNotNull(teacher);
        Assertions.assertEquals("USER", teacher.getRole());
        Assertions.assertEquals("TEACHER", teacher.getUserType());

        // 错误密码拦截
        Assertions.assertThrows(BusinessException.class, () -> userService.login("admin", "wrongpassword"));
        // 不存在账号拦截
        Assertions.assertThrows(BusinessException.class, () -> userService.login("nonexistent_user", "123456"));
    }

    /**
     * 3. 验证设备多条件组合查询
     */
    @Test
    public void testEquipmentCombinedQuery() {
        EquipmentQueryDTO query = new EquipmentQueryDTO();
        // 搜索计算机工程学院实验室下的空闲设备
        query.setLabId(1L);
        query.setStatus(0); // 空闲
        IPage<LabEquipment> page = equipmentService.queryEquipmentPage(query);
        Assertions.assertNotNull(page);
        Assertions.assertFalse(page.getRecords().isEmpty());
        for (LabEquipment item : page.getRecords()) {
            Assertions.assertEquals(1L, item.getLabId());
            Assertions.assertEquals(0, item.getStatus());
        }

        // 模糊搜索
        EquipmentQueryDTO fuzzyQuery = new EquipmentQueryDTO();
        fuzzyQuery.setKeyword("示波器");
        IPage<LabEquipment> fuzzyPage = equipmentService.queryEquipmentPage(fuzzyQuery);
        Assertions.assertNotNull(fuzzyPage);
        Assertions.assertTrue(fuzzyPage.getTotal() >= 1);
        Assertions.assertTrue(fuzzyPage.getRecords().get(0).getEqName().contains("示波器"));
    }

    /**
     * 4. 验证设备借用与归还事务完整流转
     */
    @Test
    @Transactional // 自动回滚，保护测试数据
    public void testBorrowAndReturnWorkflow() {
        // 选用一台空闲设备 (eqId=1, 高性能图形工作站)
        LabEquipment eq = equipmentService.getById(1L);
        Assertions.assertNotNull(eq);
        Assertions.assertEquals(0, eq.getStatus(), "初始应为空闲状态");

        // 模拟学生 23040201 (userId=4) 借用
        Long recordId = borrowRecordService.borrowEquipment(
                1L, 4L, "网站设计与开发实训课程测试", LocalDateTime.now().plusDays(3)
        );
        Assertions.assertNotNull(recordId);

        // 验证设备状态变更为借出 (status=1)
        LabEquipment borrowedEq = equipmentService.getById(1L);
        Assertions.assertEquals(1, borrowedEq.getStatus(), "借用后状态必须流转为借出(1)");

        // 验证不能重复借用已被借出的设备
        Assertions.assertThrows(BusinessException.class, () -> {
            borrowRecordService.borrowEquipment(1L, 5L, "冲突借用测试", null);
        });

        // 验证借用中的设备严禁归档
        Assertions.assertThrows(BusinessException.class, () -> {
            equipmentService.archiveEquipment(1L);
        });

        // 验证非借用人不能擅自归还 (安全拦截)
        Assertions.assertThrows(BusinessException.class, () -> {
            borrowRecordService.returnEquipment(recordId, 5L, false);
        });

        // 正确归还设备
        borrowRecordService.returnEquipment(recordId, 4L, false);

        // 验证设备状态已恢复为空闲 (status=0)
        LabEquipment returnedEq = equipmentService.getById(1L);
        Assertions.assertEquals(0, returnedEq.getStatus(), "归还后设备状态必须恢复为空闲(0)");

        // 验证记录已更新为已归还
        EquipmentBorrowRecord record = borrowRecordService.getById(recordId);
        Assertions.assertEquals("RETURNED", record.getRecordStatus());
        Assertions.assertNotNull(record.getActualReturnTime());
    }

    /**
     * 5. 验证设备资产编号防重
     */
    @Test
    @Transactional
    public void testDuplicateAssetCodeValidation() {
        EquipmentForm form = new EquipmentForm();
        form.setAssetCode("DEMO-COM-001"); // 已存在编号
        form.setEqName("重复测试设备");
        form.setLabId(1L);
        form.setCategory("计算机硬件");
        form.setStatus(0);

        Assertions.assertThrows(BusinessException.class, () -> equipmentService.saveEquipment(form));
    }

    /**
     * 6. 验证全站统计指标动态汇总自 MySQL
     */
    @Test
    public void testDashboardStats() {
        DashboardStatsDTO stats = borrowRecordService.getDashboardStats(1L, true);
        Assertions.assertNotNull(stats);
        Assertions.assertTrue(stats.getTotalEquipment() >= 9);
        Assertions.assertTrue(stats.getAvailableEquipment() >= 1);
        Assertions.assertTrue(stats.getBorrowedEquipment() >= 1);
        Assertions.assertTrue(stats.getTotalLabs() >= 3);
        Assertions.assertFalse(stats.getLabStats().isEmpty());
    }

    /**
     * 7. 验证全站教师称呼集中规范 (姓＋老师)
     */
    @Test
    public void testTeacherNamingRule() {
        Assertions.assertEquals("张老师", TeacherNameUtil.formatTeacherName("张三"));
        Assertions.assertEquals("李老师", TeacherNameUtil.formatTeacherName("李四"));
        Assertions.assertEquals("欧阳老师", TeacherNameUtil.formatTeacherName("欧阳晓华"));
        Assertions.assertEquals("诸葛老师", TeacherNameUtil.formatTeacherName("诸葛孔明"));
        Assertions.assertEquals("暂未设置", TeacherNameUtil.formatTeacherName(null));

        SysUser student = new SysUser();
        student.setUserType("STUDENT");
        student.setRealName("陈大明");
        Assertions.assertEquals("陈大明同学", TeacherNameUtil.formatUserDisplayName(student), "学生不得称呼为老师");
    }
}

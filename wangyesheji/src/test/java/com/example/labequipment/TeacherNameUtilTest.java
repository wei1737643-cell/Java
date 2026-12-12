package com.example.labequipment;

import com.example.labequipment.entity.SysUser;
import com.example.labequipment.util.TeacherNameUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TeacherNameUtilTest {

    @Test
    public void testFormatTeacherName() {
        Assertions.assertEquals("张老师", TeacherNameUtil.formatTeacherName("张三"));
        Assertions.assertEquals("李老师", TeacherNameUtil.formatTeacherName("李四"));
        Assertions.assertEquals("王老师", TeacherNameUtil.formatTeacherName("王五"));
        Assertions.assertEquals("欧阳老师", TeacherNameUtil.formatTeacherName("欧阳晓华"));
        Assertions.assertEquals("诸葛老师", TeacherNameUtil.formatTeacherName("诸葛孔明"));
        Assertions.assertEquals("司马老师", TeacherNameUtil.formatTeacherName("司马光"));
        Assertions.assertEquals("张老师", TeacherNameUtil.formatTeacherName("张老师"));
        Assertions.assertEquals("张老师", TeacherNameUtil.formatTeacherName("张三教授"));
        Assertions.assertEquals("暂未设置", TeacherNameUtil.formatTeacherName(null));
        Assertions.assertEquals("暂未设置", TeacherNameUtil.formatTeacherName("   "));
    }

    @Test
    public void testFormatUserDisplayName() {
        SysUser teacher = new SysUser();
        teacher.setRole("USER");
        teacher.setUserType("TEACHER");
        teacher.setRealName("张建国");
        Assertions.assertEquals("张老师", TeacherNameUtil.formatUserDisplayName(teacher));

        SysUser student = new SysUser();
        student.setRole("USER");
        student.setUserType("STUDENT");
        student.setRealName("陈大明");
        Assertions.assertEquals("陈大明同学", TeacherNameUtil.formatUserDisplayName(student));

        SysUser admin = new SysUser();
        admin.setRole("ADMIN");
        admin.setUserType("ADMIN");
        admin.setRealName("系统管理员");
        Assertions.assertEquals("系统管理员", TeacherNameUtil.formatUserDisplayName(admin));
    }
}

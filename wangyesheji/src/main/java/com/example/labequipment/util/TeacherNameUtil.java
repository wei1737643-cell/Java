package com.example.labequipment.util;

import com.example.labequipment.entity.SysUser;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 全站教师称呼与用户姓名展示规范工具类
 * 
 * 核心规范：
 * 1. 所有老师的姓名统一显示为“姓＋老师”（如：张三 -> 张老师，欧阳某某 -> 欧阳老师）。
 * 2. 对复姓保留完整复姓（如：欧阳、诸葛、司马等）。
 * 3. 避免“张老师老师”、“张先生”、“张教授”等不规范格式。
 * 4. 姓名为空时显示“暂未设置”。
 * 5. 学生姓名不适用此规则，保持学生正常称呼（例如：陈大明同学）。
 */
@Component("teacherNameUtil")
public class TeacherNameUtil {

    /**
     * 常见汉字复姓集合
     */
    private static final Set<String> COMPOUND_SURNAMES = new HashSet<>(Arrays.asList(
            "欧阳", "诸葛", "司马", "上官", "皇甫", "慕容", "端木", "独孤", "东方", "南宫",
            "万俟", "夏侯", "尉迟", "公孙", "仲孙", "轩辕", "令狐", "钟离", "宇文", "长孙",
            "鲜于", "司徒", "司空", "呼延", "百里", "东郭", "西门", "申屠", "公羊", "赫连"
    ));

    /**
     * 将教师真实姓名格式化为“姓＋老师”
     *
     * @param rawName 原始姓名或负责人姓名
     * @return 规范化称呼，如“张老师”、“欧阳老师”；为空则返回“暂未设置”
     */
    public static String formatTeacherName(String rawName) {
        if (rawName == null || rawName.trim().isEmpty()) {
            return "暂未设置";
        }
        String cleanName = rawName.trim();

        // 如果已经是"XX老师"，提取前面的姓氏重新规范，防止出现"张老师老师"
        if (cleanName.endsWith("老师")) {
            cleanName = cleanName.substring(0, cleanName.length() - 2).trim();
            if (cleanName.isEmpty()) {
                return "暂未设置";
            }
        }

        // 去除常见的先生、教授、女士等称谓干扰
        cleanName = cleanName.replaceAll("(先生|女士|教授|副教授|工程师|实验师|讲师|主任)$", "").trim();
        if (cleanName.isEmpty()) {
            return "暂未设置";
        }

        // 提取姓氏 (优先匹配复姓)
        String surname;
        if (cleanName.length() >= 2) {
            String firstTwoChars = cleanName.substring(0, 2);
            if (COMPOUND_SURNAMES.contains(firstTwoChars)) {
                surname = firstTwoChars;
            } else {
                surname = cleanName.substring(0, 1);
            }
        } else {
            surname = cleanName;
        }

        return surname + "老师";
    }

    /**
     * 格式化系统用户的全站展示名称
     *
     * @param user 系统用户实体
     * @return 适合展示的称呼
     */
    public static String formatUserDisplayName(SysUser user) {
        if (user == null) {
            return "访客";
        }
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            return user.getRealName() != null ? user.getRealName() : "系统管理员";
        }
        if ("TEACHER".equalsIgnoreCase(user.getUserType())) {
            return formatTeacherName(user.getRealName());
        }
        // 学生用户
        if (user.getRealName() != null && !user.getRealName().trim().isEmpty()) {
            return user.getRealName().trim() + "同学";
        }
        return user.getUsername();
    }
}

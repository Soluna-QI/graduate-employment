package com.employment.constants;

/**
 * 投递申请状态常量
 * 状态流转规则：
 * 1. PENDING (1) -> VIEWED (2) [企业查看]
 * 2. VIEWED (2) -> INTERVIEW_INVITED (3) [企业邀请面试]
 * 3. VIEWED (2) -> REJECTED (6) [企业拒绝]
 * 4. INTERVIEW_INVITED (3) -> INTERVIEW_ACCEPTED (4) [学生接受]
 * 5. INTERVIEW_INVITED (3) -> REJECTED (6) [学生拒绝]
 * 6. INTERVIEW_ACCEPTED (4) -> HIRED (5) [企业录用]
 * 7. INTERVIEW_ACCEPTED (4) -> REJECTED (6) [企业未录用]
 */
public class ApplicationStatus {
    // 待处理（学生投递后的初始状态）
    public static final Integer PENDING = 1;

    // 已查看（企业查看了简历）
    public static final Integer VIEWED = 2;

    // 面试邀请（企业发送面试邀请）
    public static final Integer INTERVIEW_INVITED = 3;

    // 面试已接受（学生接受面试邀请）
    public static final Integer INTERVIEW_ACCEPTED = 4;

    // 已录用（面试后企业录用）
    public static final Integer HIRED = 5;

    // 已拒绝（任何流程中的拒绝）
    public static final Integer REJECTED = 6;

    /**
     * 获取状态的中文描述
     */
    public static String getStatusName(Integer status) {
        if (status == null) return "未知";
        if (status.equals(PENDING)) return "待处理";
        if (status.equals(VIEWED)) return "已查看";
        if (status.equals(INTERVIEW_INVITED)) return "面试邀请中";
        if (status.equals(INTERVIEW_ACCEPTED)) return "面试已接受";
        if (status.equals(HIRED)) return "已录用";
        if (status.equals(REJECTED)) return "已拒绝";
        return "未知状态";
    }

    /**
     * 判断学生是否可以取消投递（仅在PENDING或VIEWED状态）
     */
    public static boolean canStudentCancel(Integer status) {
        return status != null && (status == PENDING || status == VIEWED);
    }

    /**
     * 判断学生是否可以接受面试（仅在INTERVIEW_INVITED状态）
     */
    public static boolean canStudentAcceptInterview(Integer status) {
        return status != null && status == INTERVIEW_INVITED;
    }

    /**
     * 判断学生是否可以拒绝面试（仅在INTERVIEW_INVITED状态）
     */
    public static boolean canStudentRejectInterview(Integer status) {
        return status != null && status == INTERVIEW_INVITED;
    }

    /**
     * 判断企业是否可以查看简历（仅在PENDING状态）
     */
    public static boolean canCompanyView(Integer status) {
        return status != null && status == PENDING;
    }

    /**
     * 判断企业是否可以邀请面试（仅在VIEWED状态）
     */
    public static boolean canCompanyInviteInterview(Integer status) {
        return status != null && status == VIEWED;
    }

    /**
     * 判断企业是否可以拒绝投递（仅在VIEWED或INTERVIEW_ACCEPTED状态）
     */
    public static boolean canCompanyReject(Integer status) {
        return status != null && (status == VIEWED || status == INTERVIEW_ACCEPTED);
    }

    /**
     * 判断企业是否可以录用（仅在INTERVIEW_ACCEPTED状态）
     */
    public static boolean canCompanyHire(Integer status) {
        return status != null && status == INTERVIEW_ACCEPTED;
    }

    /**
     * 企业查看简历的状态流转
     */
    public static Integer view(Integer status) {
        if (!canCompanyView(status)) {
            throw new IllegalArgumentException("当前状态不允许查看简历");
        }
        return VIEWED;
    }

    /**
     * 企业邀请面试的状态流转
     */
    public static Integer inviteInterview(Integer status) {
        if (!canCompanyInviteInterview(status)) {
            throw new IllegalArgumentException("当前状态不允许邀请面试");
        }
        return INTERVIEW_INVITED;
    }

    /**
     * 企业拒绝的状态流转
     */
    public static Integer reject(Integer status) {
        if (!canCompanyReject(status)) {
            throw new IllegalArgumentException("当前状态不允许拒绝");
        }
        return REJECTED;
    }

    /**
     * 学生接受面试的状态流转
     */
    public static Integer acceptInterview(Integer status) {
        if (!canStudentAcceptInterview(status)) {
            throw new IllegalArgumentException("当前状态不允许接受面试");
        }
        return INTERVIEW_ACCEPTED;
    }

    /**
     * 学生拒绝面试的状态流转
     */
    public static Integer rejectInterview(Integer status) {
        if (!canStudentRejectInterview(status)) {
            throw new IllegalArgumentException("当前状态不允许拒绝面试");
        }
        return REJECTED;
    }

    /**
     * 企业录用的状态流转
     */
    public static Integer hire(Integer status) {
        if (!canCompanyHire(status)) {
            throw new IllegalArgumentException("当前状态不允许录用");
        }
        return HIRED;
    }
}

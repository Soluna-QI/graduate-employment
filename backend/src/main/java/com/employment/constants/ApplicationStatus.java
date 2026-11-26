package com.employment.constants;

/**
 * Job application status constants and transition helpers.
 * Transition rules:
 * 1. PENDING (1) -> VIEWED (2) [company views resume]
 * 2. VIEWED (2) -> INTERVIEW_INVITED (3) [company invites to interview]
 * 3. VIEWED (2) -> REJECTED (6) [company rejects]
 * 4. INTERVIEW_INVITED (3) -> INTERVIEW_ACCEPTED (4) [student accepts]
 * 5. INTERVIEW_INVITED (3) -> REJECTED (6) [student declines]
 * 6. INTERVIEW_ACCEPTED (4) -> HIRED (5) [company hires]
 * 7. INTERVIEW_ACCEPTED (4) -> REJECTED (6) [company declines after interview]
 */
public class ApplicationStatus {
    // Initial status after student submits resume
    public static final Integer PENDING = 1;

    // Company has reviewed the application
    public static final Integer VIEWED = 2;

    // Company sent an interview invitation
    public static final Integer INTERVIEW_INVITED = 3;

    // Student accepted the interview invitation
    public static final Integer INTERVIEW_ACCEPTED = 4;

    // Student has been hired
    public static final Integer HIRED = 5;

    // Application rejected or declined
    public static final Integer REJECTED = 6;

    /**
     * Returns localized display name for a status code.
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

    /** Returns true when student can cancel the application (PENDING or VIEWED). */
    public static boolean canStudentCancel(Integer status) {
        return PENDING.equals(status) || VIEWED.equals(status);
    }

    /** Returns true when student can accept an interview invitation. */
    public static boolean canStudentAcceptInterview(Integer status) {
        return INTERVIEW_INVITED.equals(status);
    }

    /** Returns true when student can decline an interview invitation. */
    public static boolean canStudentRejectInterview(Integer status) {
        return INTERVIEW_INVITED.equals(status);
    }

    /** Returns true when company can mark the resume as viewed. */
    public static boolean canCompanyView(Integer status) {
        return PENDING.equals(status);
    }

    /** Returns true when company can send an interview invitation. */
    public static boolean canCompanyInviteInterview(Integer status) {
        return VIEWED.equals(status);
    }

    /** Returns true when company can reject the application. */
    public static boolean canCompanyReject(Integer status) {
        return PENDING.equals(status) || VIEWED.equals(status)
                || INTERVIEW_INVITED.equals(status) || INTERVIEW_ACCEPTED.equals(status);
    }

    /** Returns true when company can hire the applicant. */
    public static boolean canCompanyHire(Integer status) {
        return INTERVIEW_INVITED.equals(status) || INTERVIEW_ACCEPTED.equals(status);
    }

    /** Transition application status when viewed by company. */
    public static Integer view(Integer status) {
        if (!canCompanyView(status)) {
            throw new IllegalArgumentException("当前状态不允许查看简历");
        }
        return VIEWED;
    }

    /** Transition application status when company invites student to interview. */
    public static Integer inviteInterview(Integer status) {
        if (!canCompanyInviteInterview(status)) {
            throw new IllegalArgumentException("当前状态不允许邀请面试");
        }
        return INTERVIEW_INVITED;
    }

    /** Transition application status when rejected by company. */
    public static Integer reject(Integer status) {
        if (!canCompanyReject(status)) {
            throw new IllegalArgumentException("当前状态不允许拒绝");
        }
        return REJECTED;
    }

    /** Transition application status when student accepts interview invitation. */
    public static Integer acceptInterview(Integer status) {
        if (!canStudentAcceptInterview(status)) {
            throw new IllegalArgumentException("当前状态不允许接受面试");
        }
        return INTERVIEW_ACCEPTED;
    }

    /** Transition application status when student declines interview invitation. */
    public static Integer rejectInterview(Integer status) {
        if (!canStudentRejectInterview(status)) {
            throw new IllegalArgumentException("当前状态不允许拒绝面试");
        }
        return REJECTED;
    }

    /** Transition application status when company hires the student. */
    public static Integer hire(Integer status) {
        if (!canCompanyHire(status)) {
            throw new IllegalArgumentException("当前状态不允许录用");
        }
        return HIRED;
    }
}

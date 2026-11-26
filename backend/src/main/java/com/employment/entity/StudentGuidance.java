package com.employment.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "student_guidance")
public class StudentGuidance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty("id")
    private Integer id;

    @Column(name = "student_id", nullable = false)
    @JsonProperty("student_id")
    private Integer studentId;

    @Column(name = "student_name", length = 100)
    @JsonProperty("student_name")
    private String studentName;

    @Column(name = "teacher_id", nullable = false)
    @JsonProperty("teacher_id")
    private Integer teacherId;

    @Column(name = "teacher_name", length = 100)
    @JsonProperty("teacher_name")
    private String teacherName;

    @Column(name = "guidance_type", length = 50)
    @JsonProperty("guidance_type")
    private String guidanceType; // Career guidance, counseling, resume review, interview prep, etc.

    @Column(name = "content", columnDefinition = "TEXT")
    @JsonProperty("content")
    private String content;

    @Column(name = "follow_up_status", columnDefinition = "TINYINT DEFAULT 1")
    @JsonProperty("follow_up_status")
    private Integer followUpStatus = 0; // 0: pending, 1: in progress, 2: completed

    @Column(name = "next_follow_time")
    @JsonProperty("next_follow_time")
    private LocalDateTime nextFollowTime;

    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}

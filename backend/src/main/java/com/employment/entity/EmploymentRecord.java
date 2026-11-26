package com.employment.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "employment_records")
public class EmploymentRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty("id")
    private Integer id;

    @Column(nullable = false)
    @JsonProperty("student_id")
    private Integer studentId;

    @Column(length = 100)
    @JsonProperty("student_name")
    private String studentName;

    @Column(nullable = false)
    @JsonProperty("company_id")
    private Integer companyId;

    @Column(length = 200)
    @JsonProperty("company_name")
    private String companyName;

    @Column(nullable = false)
    @JsonProperty("position_id")
    private Integer positionId;

    @Column(length = 200)
    @JsonProperty("position_name")
    private String positionName;

    @Column(columnDefinition = "TINYINT DEFAULT 1")
    @JsonProperty("employment_status")
    private Integer employmentStatus = 1; // 1: signed, 2: onboarded, 3: resigned

    @Column(name = "sign_date")
    @JsonProperty("sign_date")
    private LocalDateTime signDate;

    @Column(name = "start_date")
    @JsonProperty("start_date")
    private LocalDateTime startDate;

    @Column(precision = 10, scale = 2)
    @JsonProperty("salary")
    private BigDecimal salary;

    @Column(length = 100)
    @JsonProperty("contract_period")
    private String contractPeriod;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(length = 50)
    @JsonProperty("teacher_id")
    private Integer teacherId;

    @Column(length = 100)
    @JsonProperty("teacher_name")
    private String teacherName;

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

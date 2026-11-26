package com.employment.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "positions")
public class Position {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty("id")
    private Integer id;

    @Column(name = "company_id", nullable = false)
    @JsonProperty("company_id")
    private Integer companyId;

    @Column(name = "position_name", nullable = false, length = 200)
    @JsonProperty("position_name")
    private String positionName;

    @Column(name = "job_type", length = 50)
    @JsonProperty("job_type")
    private String jobType;

    @Column(name = "salary_min", precision = 10, scale = 2)
    @JsonProperty("salary_min")
    private BigDecimal salaryMin;

    @Column(name = "salary_max", precision = 10, scale = 2)
    @JsonProperty("salary_max")
    private BigDecimal salaryMax;

    @Column(name = "location", length = 100)
    private String location;

    @Column(name = "requirements", columnDefinition = "TEXT")
    private String requirements;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "recruit_num")
    @JsonProperty("recruit_num")
    private Integer recruitNum = 1;

    @Column(name = "status", columnDefinition = "TINYINT DEFAULT 1")
    private Integer status = 1;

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

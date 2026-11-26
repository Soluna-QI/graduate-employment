package com.employment.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "applications")
public class Application {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "student_id", nullable = false)
    @JsonProperty("student_id")
    private Integer studentId;

    @Column(name = "position_id", nullable = false)
    @JsonProperty("position_id")
    private Integer positionId;

    @Column(name = "company_id", nullable = false)
    @JsonProperty("company_id")
    private Integer companyId;

    @Column(columnDefinition = "TINYINT DEFAULT 1")
    private Integer status = 1;

    @Column(columnDefinition = "TEXT")
    @JsonAlias({"resume_file"})
    private String resume;

    @JsonProperty("apply_time")
    @Column(name = "apply_time", updatable = false)
    private LocalDateTime applyTime;

    @Transient
    @JsonProperty("resume_file")
    public String getResumeFile() {
        return resume;
    }

    @PrePersist
    protected void onCreate() {
        applyTime = LocalDateTime.now();
        if (status == null) {
            status = 1;
        }
    }
}

package com.employment.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "interview_feedback")
public class InterviewFeedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty("id")
    private Integer id;

    @Column(nullable = false)
    @JsonProperty("application_id")
    private Integer applicationId;

    @Column(length = 50)
    @JsonProperty("feedback_type")
    private String feedbackType; // student, company

    @Column(nullable = false)
    @JsonProperty("user_id")
    private Integer userId;

    @Column(length = 100)
    @JsonProperty("user_name")
    private String userName;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(columnDefinition = "INT DEFAULT 0")
    @JsonProperty("rating")
    private Integer rating = 0;

    @Column(columnDefinition = "TINYINT DEFAULT 1")
    private Integer status = 1;

    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}

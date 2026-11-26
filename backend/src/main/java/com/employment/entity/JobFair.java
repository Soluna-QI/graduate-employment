package com.employment.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "job_fairs")
public class JobFair {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty("id")
    private Integer id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 100)
    private String location;

    @Column(name = "fair_time")
    @JsonProperty("fair_time")
    private LocalDateTime fairTime;

    @Column(name = "end_time")
    @JsonProperty("end_time")
    private LocalDateTime endTime;

    @Column(name = "organizer")
    @JsonProperty("organizer")
    private String organizer;

    @Column(name = "contact_phone")
    @JsonProperty("contact_phone")
    private String contactPhone;

    @Column(columnDefinition = "INT DEFAULT 0")
    @JsonProperty("max_participants")
    private Integer maxParticipants = 0;

    @Column(columnDefinition = "INT DEFAULT 0")
    @JsonProperty("current_participants")
    private Integer currentParticipants = 0;

    @Column(columnDefinition = "TINYINT DEFAULT 1")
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

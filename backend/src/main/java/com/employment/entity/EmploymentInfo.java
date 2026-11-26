package com.employment.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "employment_info")
public class EmploymentInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty("id")
    private Integer id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 50)
    @JsonProperty("info_type")
    private String infoType;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(length = 255)
    private String coverImage;

    @Column(length = 20)
    @JsonProperty("author_name")
    private String authorName;

    @Column(nullable = false)
    @JsonProperty("author_type")
    private String authorType; // admin, teacher

    @Column(nullable = false)
    @JsonProperty("author_id")
    private Integer authorId;

    @Column(name = "view_count", nullable = false)
    @JsonProperty("view_count")
    private Integer viewCount = 0;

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

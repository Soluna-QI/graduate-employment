package com.employment.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "posts")
public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty("id")
    private Integer id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(length = 50)
    @JsonProperty("post_type")
    private String postType; // article, activity

    @Column(nullable = false, length = 50)
    @JsonProperty("user_type")
    private String userType; // student, company

    @Column(nullable = false)
    @JsonProperty("user_id")
    private Integer userId;

    @Column(length = 100)
    @JsonProperty("user_name")
    private String userName;

    @Column(length = 255)
    @JsonProperty("cover_image")
    private String coverImage;

    @Column(columnDefinition = "INT DEFAULT 0")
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

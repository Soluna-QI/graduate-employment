package com.employment.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "messages")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty("id")
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(nullable = false, length = 200)
    private String subject;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(length = 50)
    @JsonProperty("user_type")
    private String userType; // student, company, visitor

    @Column(name = "user_id")
    @JsonProperty("user_id")
    private Integer userId;

    @Column(columnDefinition = "TEXT")
    private String reply;

    @Column(name = "reply_time")
    @JsonProperty("reply_time")
    private LocalDateTime replyTime;

    @Column(length = 100)
    @JsonProperty("reply_by")
    private String replyBy;

    @Column(columnDefinition = "TINYINT DEFAULT 1")
    @JsonProperty("is_replied")
    private Integer isReplied = 0;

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

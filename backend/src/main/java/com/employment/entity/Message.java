package com.employment.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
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
    @JsonAlias({"authorName", "student_name"})
    private String name;

    @Column(length = 100)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(nullable = false, length = 200)
    @JsonAlias({"title"})
    private String subject;

    @Column(length = 50)
    private String type;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(length = 50)
    @JsonProperty("user_type")
    @JsonAlias({"userType"})
    private String userType;

    @Column(name = "user_id")
    @JsonProperty("user_id")
    @JsonAlias({"userId"})
    private Integer userId;

    @Column(columnDefinition = "TEXT")
    private String reply;

    @Column(name = "reply_time")
    @JsonProperty("reply_time")
    private LocalDateTime replyTime;

    @Column(length = 100)
    @JsonProperty("reply_by")
    private String replyBy;

    @Column(columnDefinition = "TINYINT DEFAULT 0")
    @JsonProperty("is_replied")
    private Integer isReplied = 0;

    @Column(name = "create_time", updatable = false)
    @JsonProperty("create_time")
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @Transient
    @JsonProperty("title")
    public String getTitleAlias() {
        return subject;
    }

    @Transient
    @JsonProperty("authorName")
    public String getAuthorNameAlias() {
        return name;
    }

    @Transient
    @JsonProperty("student_name")
    public String getStudentNameAlias() {
        return name;
    }

    @Transient
    @JsonProperty("status")
    public Integer getStatusAlias() {
        return isReplied != null ? isReplied : 0;
    }

    @Transient
    @JsonProperty("createdAt")
    public LocalDateTime getCreatedAtAlias() {
        return createTime;
    }

    @Transient
    @JsonProperty("repliedAt")
    public LocalDateTime getRepliedAtAlias() {
        return replyTime;
    }

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
        if (name == null || name.isBlank()) {
            name = "匿名用户";
        }
        if (subject == null || subject.isBlank()) {
            subject = "咨询留言";
        }
        if (isReplied == null) {
            isReplied = 0;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}

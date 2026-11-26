package com.employment.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "classes")
public class Clazz {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "major_id", nullable = false)
    @JsonAlias({"major_id"})
    private Integer majorId;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 50)
    private String code;

    @Column(length = 20)
    private String grade;

    @Column(length = 20)
    private String headTeacher;

    @Column(length = 20)
    private String phone;

    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer studentCount = 0;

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

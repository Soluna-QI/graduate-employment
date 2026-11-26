package com.employment.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "system_logs")
public class SystemLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 50)
    private String username;

    @Column(length = 20)
    private String userType;

    @Column(length = 100)
    private String operation;

    @Column(length = 100)
    private String module;

    @Column(length = 100)
    private String ip;

    @Column(length = 500)
    private String description;

    @Column(columnDefinition = "TEXT")
    private String params;

    @Column(columnDefinition = "TINYINT DEFAULT 1")
    private Integer status = 1;

    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer executionTime = 0;

    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}

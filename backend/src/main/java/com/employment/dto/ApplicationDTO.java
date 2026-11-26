package com.employment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ApplicationDTO {
    @JsonProperty("id")
    private Integer id;

    @JsonProperty("student_id")
    private Integer studentId;

    @JsonProperty("position_id")
    private Integer positionId;

    @JsonProperty("position_name")
    private String positionName;

    @JsonProperty("company_id")
    private Integer companyId;

    @JsonProperty("company_name")
    private String companyName;

    @JsonProperty("student_name")
    private String studentName;

    @JsonProperty("student_gender")
    private String studentGender;

    @JsonProperty("student_phone")
    private String studentPhone;

    @JsonProperty("student_email")
    private String studentEmail;

    @JsonProperty("student_college")
    private String studentCollege;

    @JsonProperty("student_major")
    private String studentMajor;

    @JsonProperty("student_grade")
    private String studentGrade;

    @JsonProperty("student_class")
    private String studentClass;

    private Integer status;

    private String resume;

    @JsonProperty("apply_time")
    private LocalDateTime applyTime;

    @JsonProperty("status_name")
    private String statusName;

    @JsonProperty("resume_file")
    public String getResumeFile() {
        return resume;
    }
}

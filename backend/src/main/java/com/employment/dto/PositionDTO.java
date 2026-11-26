package com.employment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PositionDTO {
    @JsonProperty("id")
    private Integer id;

    @JsonProperty("company_id")
    private Integer companyId;

    @JsonProperty("company_name")
    private String companyName;

    @JsonProperty("position_name")
    private String positionName;

    @JsonProperty("job_type")
    private String jobType;

    @JsonProperty("salary_min")
    private BigDecimal salaryMin;

    @JsonProperty("salary_max")
    private BigDecimal salaryMax;

    private String location;

    private String requirements;

    private String description;

    @JsonProperty("recruit_num")
    private Integer recruitNum;

    private Integer status;

    @JsonProperty("create_time")
    private LocalDateTime createTime;

    @JsonProperty("update_time")
    private LocalDateTime updateTime;
}

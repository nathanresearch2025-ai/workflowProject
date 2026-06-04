package com.example.wf.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskItem {
    private String taskId;
    private String taskName;
    private String taskDefKey;
    private String processInstanceId;
    private String applicant;
    private String applicantName;
    private BigDecimal money;
    private String reason;
    private Date createTime;
}

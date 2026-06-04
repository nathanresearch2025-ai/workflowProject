package com.example.wf.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reimbursement {
    private Long id;
    private BigDecimal money;
    private String reason;
    private String applicant;
    private String procInsId;
    private String status;
    private Date createTime;
    private Date updateTime;
}

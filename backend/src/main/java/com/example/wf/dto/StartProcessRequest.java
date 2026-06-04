package com.example.wf.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StartProcessRequest {
    private String userId;
    private BigDecimal amount;
    private String reason;
}

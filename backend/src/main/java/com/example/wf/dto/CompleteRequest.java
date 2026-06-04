package com.example.wf.dto;

import lombok.Data;

@Data
public class CompleteRequest {
    private String taskId;
    private String userId;
    private Boolean approved;
    private String comment;
}

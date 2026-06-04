package com.example.wf.controller;

import com.example.wf.dto.CompleteRequest;
import com.example.wf.dto.StartProcessRequest;
import com.example.wf.dto.TaskItem;
import com.example.wf.model.Reimbursement;
import com.example.wf.service.ProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/process")
@CrossOrigin(origins = "*")
public class ProcessController {

    @Autowired
    private ProcessService processService;

    @PostMapping("/start")
    public Map<String, Object> start(@RequestBody StartProcessRequest req) {
        return processService.start(req);
    }

    @GetMapping("/tasks")
    public List<TaskItem> tasks(@RequestParam String userId) {
        return processService.listTasksByUser(userId);
    }

    @PostMapping("/complete")
    public Map<String, Object> complete(@RequestBody CompleteRequest req) {
        String result = processService.complete(req);
        Map<String, Object> resp = new HashMap<>();
        resp.put("message", result);
        return resp;
    }

    @GetMapping("/my")
    public List<Reimbursement> my(@RequestParam String userId) {
        return processService.myApplications(userId);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Map<String, Object> handleIllegal(IllegalArgumentException e) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("error", true);
        resp.put("message", e.getMessage());
        return resp;
    }
}

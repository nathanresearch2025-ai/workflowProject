package com.example.wf.service;

import com.example.wf.dto.CompleteRequest;
import com.example.wf.dto.StartProcessRequest;
import com.example.wf.dto.TaskItem;
import com.example.wf.model.Reimbursement;
import com.example.wf.model.User;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProcessService {

    public static final String PROCESS_KEY = "reimbursementProcess";

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserService userService;

    @Autowired
    private ReimbursementService reimbursementService;

    @Transactional
    public Map<String, Object> start(StartProcessRequest req) {
        if (req.getAmount() == null || req.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("报销金额必须大于 0");
        }
        User u = userService.getById(req.getUserId());
        if (!"ROLE_EMPLOYEE".equals(u.getRole())) {
            throw new IllegalArgumentException("仅员工可以发起报销: " + u.getName());
        }

        Map<String, Object> vars = new HashMap<>();
        vars.put("applicant", u.getUserId());
        vars.put("applicantName", u.getName());
        vars.put("amount", req.getAmount());
        vars.put("reason", req.getReason());


        String procInsId = runtimeService.startProcessInstanceByKey(PROCESS_KEY, vars).getId();
        Long bizId = reimbursementService.create(req.getAmount(), req.getReason(), u.getUserId(), procInsId);

        Map<String, Object> resp = new HashMap<>();
        resp.put("processInstanceId", procInsId);
        resp.put("reimbursementId", bizId);
        resp.put("message", "报销申请已提交,流程进入【部门经理审批】");
        return resp;
    }

    public List<TaskItem> listTasksByUser(String userId) {
        User u = userService.getById(userId);
        List<Task> tasks = taskService.createTaskQuery()
                .processDefinitionKey(PROCESS_KEY)
                .taskCandidateGroup(u.getRole())
                .orderByTaskCreateTime().desc()
                .list();
        return tasks.stream().map(this::toTaskItem).collect(Collectors.toList());
    }

    private TaskItem toTaskItem(Task t) {
        Map<String, Object> vars = taskService.getVariables(t.getId());
        TaskItem item = new TaskItem();
        item.setTaskId(t.getId());
        item.setTaskName(t.getName());
        item.setTaskDefKey(t.getTaskDefinitionKey());
        item.setProcessInstanceId(t.getProcessInstanceId());
        item.setApplicant((String) vars.get("applicant"));
        item.setApplicantName((String) vars.get("applicantName"));
        Object amount = vars.get("amount");
        if (amount instanceof BigDecimal) {
            item.setMoney((BigDecimal) amount);
        } else if (amount != null) {
            item.setMoney(new BigDecimal(amount.toString()));
        }
        item.setReason((String) vars.get("reason"));
        item.setCreateTime(t.getCreateTime());
        return item;
    }

    @Transactional
    public String complete(CompleteRequest req) {
        Task task = taskService.createTaskQuery().taskId(req.getTaskId()).singleResult();
        if (task == null) {
            throw new IllegalArgumentException("任务不存在或已处理: " + req.getTaskId());
        }
        User u = userService.getById(req.getUserId());

        // 校验当前用户角色是否在任务候选组里
        boolean inGroup = taskService.getIdentityLinksForTask(task.getId()).stream()
                .anyMatch(link -> u.getRole().equals(link.getGroupId()));
        if (!inGroup) {
            throw new IllegalArgumentException(
                    String.format("用户 %s(%s) 没有权限处理任务 %s", u.getName(), u.getRole(), task.getName()));
        }

        // 抢占式签收并完成
        taskService.claim(task.getId(), u.getUserId());
        Map<String, Object> vars = new HashMap<>();
        vars.put("approved", Boolean.TRUE.equals(req.getApproved()));
        vars.put("approveComment", req.getComment());
        vars.put("approver_" + task.getTaskDefinitionKey(), u.getUserId());
        taskService.complete(task.getId(), vars);

        return Boolean.TRUE.equals(req.getApproved()) ? "已通过" : "已驳回";
    }

    public List<Reimbursement> myApplications(String userId) {
        return reimbursementService.findByApplicant(userId);
    }
}

package com.example.wf.listener;

import com.example.wf.service.ReimbursementService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.ExecutionListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("endEventListener")
public class EndEventListener implements ExecutionListener {

    private static final Logger log = LoggerFactory.getLogger(EndEventListener.class);

    @Autowired
    private ReimbursementService reimbursementService;

    @Override
    public void notify(DelegateExecution execution) {
        String procInsId = execution.getProcessInstanceId();
        String currentAct = execution.getCurrentActivityId();
        String status;
        if ("endApproved".equals(currentAct)) {
            status = ReimbursementService.STATUS_APPROVED;
        } else if ("endRejected".equals(currentAct)) {
            status = ReimbursementService.STATUS_REJECTED;
        } else {
            log.warn("未知 EndEvent: {}", currentAct);
            return;
        }
        reimbursementService.updateStatus(procInsId, status);
        log.info("流程 {} 结束于 {},业务状态更新为 {}", procInsId, currentAct, status);
    }
}

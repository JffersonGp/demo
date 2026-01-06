package com.management.demo.infrastructure.adapter.out.audit;

import com.management.demo.application.port.out.AuditLogPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class AuditLogAdapter implements AuditLogPort {

    private static final Logger auditLogger = LoggerFactory.getLogger("AUDIT");

    @Override
    public void logProjectActivation(String projectId, String userId) {
        auditLogger.info("PROJECT_ACTIVATION - Project: {}, User: {}", projectId, userId);
    }

    @Override
    public void logTaskCompletion(String taskId, String userId, String projectId) {
        auditLogger.info("TASK_COMPLETION - Task: {}, User: {}, Project: {}", taskId, userId, projectId);
    }
}

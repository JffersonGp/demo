package com.management.demo.application.port.out;

public interface AuditLogPort {

    void logProjectActivation(String projectId, String userId);

    void logTaskCompletion(String taskId, String userId, String projectId);
}

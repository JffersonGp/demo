package com.management.demo.application.port.out;

public interface NotificationPort {

    void notifyProjectActivation(String projectId, String projectName, String ownerId);

    void notifyTaskCompletion(String taskId, String taskTitle, String projectId, String projectName);
}

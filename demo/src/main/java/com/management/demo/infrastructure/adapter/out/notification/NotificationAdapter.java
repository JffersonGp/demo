package com.management.demo.infrastructure.adapter.out.notification;

import com.management.demo.application.port.out.NotificationPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NotificationAdapter implements NotificationPort {

    private static final Logger logger = LoggerFactory.getLogger(NotificationAdapter.class);

    @Override
    public void notifyProjectActivation(String projectId, String projectName, String ownerId) {
        logger.info("NOTIFICATION: Project '{}' (ID: {}) has been activated for user {}",
                   projectName, projectId, ownerId);
        // En un escenario real, aquí se enviaría un email, push notification, etc.
    }

    @Override
    public void notifyTaskCompletion(String taskId, String taskTitle, String projectId, String projectName) {
        logger.info("NOTIFICATION: Task '{}' (ID: {}) has been completed in project '{}' (ID: {})",
                   taskTitle, taskId, projectName, projectId);
        // En un escenario real, aquí se enviaría un email, push notification, etc.
    }
}

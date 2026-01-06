package com.management.demo.application.port.in;

import com.management.demo.domain.model.Task;
import com.management.demo.domain.model.TaskId;
import com.management.demo.domain.model.UserId;

public interface CompleteTaskUseCase {

    Task completeTask(CompleteTaskCommand command);

    record CompleteTaskCommand(TaskId taskId, UserId requesterId) {
        public CompleteTaskCommand {
            if (taskId == null) {
                throw new IllegalArgumentException("Task ID cannot be null");
            }
            if (requesterId == null) {
                throw new IllegalArgumentException("Requester ID cannot be null");
            }
        }
    }
}

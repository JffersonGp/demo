package com.management.demo.application.port.in;

import com.management.demo.domain.model.TaskId;
import com.management.demo.domain.model.UserId;

public interface DeleteTaskUseCase {
    void deleteTask(DeleteTaskCommand command);

    record DeleteTaskCommand(TaskId taskId, UserId userId) {
    }
}

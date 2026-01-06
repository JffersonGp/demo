package com.management.demo.domain.model;

import java.util.Objects;
import java.util.UUID;

public record TaskId(UUID value) {

    public TaskId {
        Objects.requireNonNull(value, "TaskId cannot be null");
    }

    public static TaskId generate() {
        return new TaskId(UUID.randomUUID());
    }

    public static TaskId of(String id) {
        return new TaskId(UUID.fromString(id));
    }

    public static TaskId of(UUID id) {
        return new TaskId(id);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}

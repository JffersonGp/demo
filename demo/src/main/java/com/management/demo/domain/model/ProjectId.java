package com.management.demo.domain.model;

import java.util.Objects;
import java.util.UUID;

public record ProjectId(UUID value) {

    public ProjectId {
        Objects.requireNonNull(value, "ProjectId cannot be null");
    }

    public static ProjectId generate() {
        return new ProjectId(UUID.randomUUID());
    }

    public static ProjectId of(String id) {
        return new ProjectId(UUID.fromString(id));
    }

    public static ProjectId of(UUID id) {
        return new ProjectId(id);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}

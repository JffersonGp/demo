package com.management.demo.infrastructure.adapter.in.web.dto;

public record ProjectResponse(
    String id,
    String name,
    String status,
    int tasksCount,
    int completedTasksCount
) {}

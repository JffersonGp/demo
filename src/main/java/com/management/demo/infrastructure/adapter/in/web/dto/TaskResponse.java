package com.management.demo.infrastructure.adapter.in.web.dto;

public record TaskResponse(
    String id,
    String title,
    boolean completed
) {}

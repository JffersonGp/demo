package com.management.demo.domain.exception;

public class TaskAlreadyCompletedException extends DomainException {
    public TaskAlreadyCompletedException(String message) {
        super(message);
    }
}

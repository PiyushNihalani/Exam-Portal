package com.examportal.common.exception;

import org.springframework.http.HttpStatus;

public class DuplicateAttemptException extends ExamPortalException {
    public DuplicateAttemptException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}

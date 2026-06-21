package com.examportal.common.exception;

import org.springframework.http.HttpStatus;

public class BusinessRuleException extends ExamPortalException {
    public BusinessRuleException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}

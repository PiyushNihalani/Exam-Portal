package com.examportal.common.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends ExamPortalException {
    public ResourceNotFoundException(String resource, String identifier) {
        super(resource + " not found: " + identifier, HttpStatus.NOT_FOUND);
    }
}

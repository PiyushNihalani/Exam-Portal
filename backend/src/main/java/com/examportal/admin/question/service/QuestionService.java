package com.examportal.admin.question.service;

import com.examportal.admin.question.dto.QuestionRequest;
import com.examportal.admin.question.dto.QuestionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface QuestionService {
    QuestionResponse create(QuestionRequest request);
    QuestionResponse update(String uuid, QuestionRequest request);
    void delete(String uuid);
    QuestionResponse activate(String uuid);
    QuestionResponse deactivate(String uuid);
    QuestionResponse findByUuid(String uuid);
    Page<QuestionResponse> findAll(String categoryUuid, Pageable pageable, boolean activeOnly);
}

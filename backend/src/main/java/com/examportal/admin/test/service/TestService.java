package com.examportal.admin.test.service;

import com.examportal.admin.test.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface TestService {
    TestResponse create(TestRequest request);
    TestResponse update(String uuid, TestRequest request);
    void delete(String uuid);
    TestResponse findByUuid(String uuid);
    Page<TestResponse> findAll(Pageable pageable, boolean activeOnly);
    TestQuestionResponse addQuestion(String testUuid, AddQuestionRequest request);
    void removeQuestion(String testUuid, String questionUuid);
    List<TestQuestionResponse> getQuestions(String testUuid);
    TestResponse activate(String uuid);
    TestResponse deactivate(String uuid);
}

package com.examportal.student.service;

import com.examportal.student.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentTestService {
    Page<ActiveTestResponse> getAvailableTests(Long studentId, Pageable pageable);
    StartTestResponse startTest(Long studentId, String testUuid);
    void ping(Long studentId, String studentTestUuid, PingRequest request);
    TestResultResponse submitTest(Long studentId, String studentTestUuid, SubmitTestRequest request);
    TestResultResponse getResult(Long studentId, String studentTestUuid);
}

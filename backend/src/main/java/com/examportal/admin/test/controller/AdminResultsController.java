package com.examportal.admin.test.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.examportal.admin.test.dto.StudentResultResponse;
import com.examportal.admin.test.repository.TestQuestionRepository;
import com.examportal.common.response.ApiResponse;
import com.examportal.domain.StudentTest;
import com.examportal.student.repository.StudentTestRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin/results")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Results", description = "View student results per test")
public class AdminResultsController {

    private final StudentTestRepository studentTestRepository;
    private final TestQuestionRepository testQuestionRepository;

    @GetMapping("/{testUuid}")
    @Operation(summary = "Get all student results for a specific test")
    public ResponseEntity<ApiResponse<List<StudentResultResponse>>> getResults(
            @PathVariable String testUuid) {

        List<StudentTest> studentTests = studentTestRepository.findByTestUuid(testUuid);
        int totalMarks = studentTests.isEmpty()
                ? 0
                : resolveTotalMarks(studentTests.get(0));

        List<StudentResultResponse> results = studentTests
                .stream()
                .map(st -> toResultResponse(st, totalMarks))
                .toList();

        return ResponseEntity.ok(ApiResponse.success(results));
    }

    private StudentResultResponse toResultResponse(StudentTest st, int totalMarks) {
        StudentResultResponse r = new StudentResultResponse();
        r.setStudentName(st.getStudent().getName());
        r.setStudentEmail(st.getStudent().getEmail());
        r.setScore(st.getScore());
        r.setTotalMarks(totalMarks);
        r.setCompleted(st.getCompleted());
        r.setStartTime(st.getStartTime());
        r.setEndTime(st.getEndTime());
        return r;
    }

    private int resolveTotalMarks(StudentTest studentTest) {
        Integer computedTotal = testQuestionRepository.sumMarksByTestId(studentTest.getTest().getId());
        if (computedTotal != null) {
            return computedTotal;
        }
        return studentTest.getTest().getTotalMarks() != null ? studentTest.getTest().getTotalMarks() : 0;
    }
}

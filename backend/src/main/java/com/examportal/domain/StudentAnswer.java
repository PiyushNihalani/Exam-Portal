package com.examportal.domain;

import com.examportal.domain.base.BaseEntity;
import com.examportal.domain.enums.AnswerOption;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "student_answer",
       uniqueConstraints = @UniqueConstraint(columnNames = {"student_test_id", "test_question_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentAnswer extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_test_id", nullable = false)
    private StudentTest studentTest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_question_id", nullable = false)
    private TestQuestion testQuestion;

    @Enumerated(EnumType.STRING)
    @Column(name = "selected_answer", nullable = false)
    private AnswerOption selectedAnswer;

    @Column(name = "is_correct", nullable = false)
    @Builder.Default
    private Boolean isCorrect = Boolean.FALSE;

    @Column(name = "marks_awarded", nullable = false)
    @Builder.Default
    private Integer marksAwarded = 0;
}

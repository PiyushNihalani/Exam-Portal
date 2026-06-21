package com.examportal.domain;

import com.examportal.domain.base.BaseEntity;
import com.examportal.domain.enums.AnswerOption;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "test_question",
       uniqueConstraints = @UniqueConstraint(columnNames = {"test_id", "question_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestQuestion extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_id", nullable = false)
    private Test test;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    // Snapshot fields - immutable after creation
    @Column(nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Column(name = "option_a", nullable = false)
    private String optionA;

    @Column(name = "option_b", nullable = false)
    private String optionB;

    @Column(name = "option_c", nullable = false)
    private String optionC;

    @Column(name = "option_d", nullable = false)
    private String optionD;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AnswerOption correctAnswer;

    @Column(nullable = false)
    @Builder.Default
    private Integer marks = 1;
}

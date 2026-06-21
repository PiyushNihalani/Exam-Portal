package com.examportal.domain;

import com.examportal.domain.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "student_test",
       uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "test_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentTest extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private AppUser student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_id", nullable = false)
    private Test test;

    @Column(name = "completed", nullable = false)
    @Builder.Default
    private Boolean completed = Boolean.FALSE;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "remaining_time_seconds")
    private Integer remainingTimeSeconds;

    @Column(name = "score", nullable = false)
    @Builder.Default
    private Integer score = 0;

    @Version
    @Column(name = "version", nullable = false)
    @Builder.Default
    private Long version = 0L;

    @OneToMany(mappedBy = "studentTest", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Builder.Default
    private List<StudentAnswer> answers = new ArrayList<>();
}

package com.examportal.entity;

import com.examportal.entity.converter.ActivityLogConverter;
import com.examportal.entity.enums.SessionStatus;
import com.examportal.entity.model.ActivityLog;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "exam_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExamSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id")
    private Assignment assignment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private User candidate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Answer> answers = new ArrayList<>();

    @Column(name = "activity_log", columnDefinition = "jsonb")
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.JSON)
    private List<ActivityLog> activityLog;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status = SessionStatus.ACTIVE;

    public void addActivityLog(ActivityLog log) {
        if (activityLog == null) {
            activityLog = new ArrayList<>();
        }
        activityLog.add(log);
    }

    public boolean isActive() {
        return status == SessionStatus.ACTIVE;
    }

    public boolean isCompleted() {
        return status == SessionStatus.SUBMITTED || status == SessionStatus.AUTO_SUBMITTED;
    }

    public LocalDateTime getExpectedEndTime() {
        return startTime.plusMinutes(exam.getDuration());
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(getExpectedEndTime());
    }

    public long getRemainingTimeInMinutes() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expectedEnd = getExpectedEndTime();
        if (now.isAfter(expectedEnd)) {
            return 0;
        }
        return java.time.Duration.between(now, expectedEnd).toMinutes();
    }
}
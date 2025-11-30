package com.examportal.repository;

import com.examportal.entity.Assignment;
import com.examportal.entity.Exam;
import com.examportal.entity.ExamSession;
import com.examportal.entity.User;
import com.examportal.entity.enums.SessionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExamSessionRepository extends JpaRepository<ExamSession, UUID> {

    Optional<ExamSession> findByAssignment(Assignment assignment);

    Page<ExamSession> findByCandidate(User candidate, Pageable pageable);

    Page<ExamSession> findByExam(Exam exam, Pageable pageable);

    Page<ExamSession> findByStatus(SessionStatus status, Pageable pageable);

    @Query("SELECT es FROM ExamSession es WHERE " +
           "(:candidate IS NULL OR es.candidate = :candidate) AND " +
           "(:exam IS NULL OR es.exam = :exam) AND " +
           "(:status IS NULL OR es.status = :status)")
    Page<ExamSession> findSessionsWithFilters(@Param("candidate") User candidate,
                                            @Param("exam") Exam exam,
                                            @Param("status") SessionStatus status,
                                            Pageable pageable);

    @Query(value = "SELECT * FROM exam_sessions es " +
           "JOIN exams e ON es.exam_id = e.id " +
           "WHERE es.status = 'ACTIVE' AND " +
           "es.start_time + (e.duration || ' minutes')::INTERVAL < :now",
           nativeQuery = true)
    List<ExamSession> findExpiredActiveSessions(@Param("now") LocalDateTime now);

    @Query("SELECT COUNT(es) FROM ExamSession es WHERE es.candidate = :candidate AND es.status = :status")
    long countByCandidateAndStatus(@Param("candidate") User candidate, @Param("status") SessionStatus status);

    @Query("SELECT COUNT(es) FROM ExamSession es WHERE es.exam = :exam AND es.status = :status")
    long countByExamAndStatus(@Param("exam") Exam exam, @Param("status") SessionStatus status);

    @Query("SELECT es FROM ExamSession es WHERE es.candidate = :candidate AND es.status = 'ACTIVE'")
    Optional<ExamSession> findActiveByCandidateId(@Param("candidate") User candidate);

    @Query("SELECT es FROM ExamSession es JOIN FETCH es.answers WHERE es.id = :sessionId")
    Optional<ExamSession> findByIdWithAnswers(@Param("sessionId") UUID sessionId);

    @Query("SELECT COUNT(es) FROM ExamSession es WHERE es.status IN ('SUBMITTED', 'AUTO_SUBMITTED')")
    long countCompletedSessions();

    @Query("SELECT COUNT(es) FROM ExamSession es WHERE es.status = 'ACTIVE'")
    long countActiveSessions();
}
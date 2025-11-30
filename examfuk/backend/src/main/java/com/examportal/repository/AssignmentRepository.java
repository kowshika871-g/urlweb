package com.examportal.repository;

import com.examportal.entity.Assignment;
import com.examportal.entity.Exam;
import com.examportal.entity.User;
import com.examportal.entity.enums.AssignmentStatus;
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
public interface AssignmentRepository extends JpaRepository<Assignment, UUID> {

    Optional<Assignment> findByAccessToken(String accessToken);

    Page<Assignment> findByCandidate(User candidate, Pageable pageable);

    Page<Assignment> findByExam(Exam exam, Pageable pageable);

    Page<Assignment> findByAssignedBy(User assignedBy, Pageable pageable);

    Page<Assignment> findByStatus(AssignmentStatus status, Pageable pageable);

    @Query("SELECT a FROM Assignment a WHERE " +
           "(:candidate IS NULL OR a.candidate = :candidate) AND " +
           "(:exam IS NULL OR a.exam = :exam) AND " +
           "(:assignedBy IS NULL OR a.assignedBy = :assignedBy) AND " +
           "(:status IS NULL OR a.status = :status)")
    Page<Assignment> findAssignmentsWithFilters(@Param("candidate") User candidate,
                                              @Param("exam") Exam exam,
                                              @Param("assignedBy") User assignedBy,
                                              @Param("status") AssignmentStatus status,
                                              Pageable pageable);

    @Query("SELECT a FROM Assignment a WHERE a.deadline < :now AND a.status IN ('PENDING', 'IN_PROGRESS')")
    List<Assignment> findExpiredAssignments(@Param("now") LocalDateTime now);

    @Query("SELECT COUNT(a) FROM Assignment a WHERE a.candidate = :candidate AND a.status = :status")
    long countByCandidateAndStatus(@Param("candidate") User candidate, @Param("status") AssignmentStatus status);

    @Query("SELECT COUNT(a) FROM Assignment a WHERE a.exam = :exam AND a.status = :status")
    long countByExamAndStatus(@Param("exam") Exam exam, @Param("status") AssignmentStatus status);

    @Query("SELECT COUNT(a) FROM Assignment a WHERE a.exam = :exam")
    long countByExam(@Param("exam") Exam exam);

    boolean existsByExamAndCandidate(Exam exam, User candidate);

    @Query("SELECT a FROM Assignment a WHERE a.candidate = :candidate AND a.status IN ('PENDING', 'IN_PROGRESS') ORDER BY a.deadline ASC")
    List<Assignment> findActiveByCandidateOrderByDeadline(@Param("candidate") User candidate);

    @Query("SELECT a FROM Assignment a WHERE a.exam.createdBy = :recruiter ORDER BY a.createdAt DESC")
    Page<Assignment> findByRecruiterOrderByCreatedAtDesc(@Param("recruiter") User recruiter, Pageable pageable);
}
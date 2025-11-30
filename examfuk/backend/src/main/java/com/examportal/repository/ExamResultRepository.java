package com.examportal.repository;

import com.examportal.entity.Exam;
import com.examportal.entity.ExamResult;
import com.examportal.entity.ExamSession;
import com.examportal.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExamResultRepository extends JpaRepository<ExamResult, UUID> {

    Optional<ExamResult> findBySession(ExamSession session);

    Page<ExamResult> findByCandidate(User candidate, Pageable pageable);

    Page<ExamResult> findByExam(Exam exam, Pageable pageable);

    Page<ExamResult> findByPassed(Boolean passed, Pageable pageable);

    @Query("SELECT er FROM ExamResult er WHERE " +
           "(:candidate IS NULL OR er.candidate = :candidate) AND " +
           "(:exam IS NULL OR er.exam = :exam) AND " +
           "(:passed IS NULL OR er.passed = :passed)")
    Page<ExamResult> findResultsWithFilters(@Param("candidate") User candidate,
                                          @Param("exam") Exam exam,
                                          @Param("passed") Boolean passed,
                                          Pageable pageable);

    @Query("SELECT AVG(er.percentage) FROM ExamResult er WHERE er.exam = :exam")
    BigDecimal findAveragePercentageByExam(@Param("exam") Exam exam);

    @Query("SELECT COUNT(er) * 100.0 / (SELECT COUNT(er2) FROM ExamResult er2 WHERE er2.exam = :exam) " +
           "FROM ExamResult er WHERE er.exam = :exam AND er.passed = true")
    BigDecimal findPassRateByExam(@Param("exam") Exam exam);

    @Query("SELECT AVG(er.timeTaken) FROM ExamResult er WHERE er.exam = :exam")
    Double findAverageTimeTakenByExam(@Param("exam") Exam exam);

    @Query("SELECT COUNT(er) FROM ExamResult er WHERE er.exam = :exam AND er.passed = :passed")
    long countByExamAndPassed(@Param("exam") Exam exam, @Param("passed") Boolean passed);

    @Query("SELECT COUNT(er) FROM ExamResult er WHERE er.candidate = :candidate AND er.passed = :passed")
    long countByCandidateAndPassed(@Param("candidate") User candidate, @Param("passed") Boolean passed);

    @Query("SELECT er FROM ExamResult er WHERE er.flaggedForReview = true ORDER BY er.gradedAt DESC")
    Page<ExamResult> findFlaggedForReview(Pageable pageable);

    @Query("SELECT er FROM ExamResult er WHERE er.exam = :exam ORDER BY er.percentage DESC")
    List<ExamResult> findByExamOrderByPercentageDesc(@Param("exam") Exam exam);

    @Query("SELECT er FROM ExamResult er WHERE er.candidate = :candidate ORDER BY er.gradedAt DESC")
    List<ExamResult> findByCandidateOrderByGradedAtDesc(@Param("candidate") User candidate);

    boolean existsBySession(ExamSession session);
}
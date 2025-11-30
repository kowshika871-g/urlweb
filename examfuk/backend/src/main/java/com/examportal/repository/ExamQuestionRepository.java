package com.examportal.repository;

import com.examportal.entity.Exam;
import com.examportal.entity.ExamQuestion;
import com.examportal.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExamQuestionRepository extends JpaRepository<ExamQuestion, UUID> {

    List<ExamQuestion> findByExamOrderByOrderNum(Exam exam);

    Optional<ExamQuestion> findByExamAndQuestion(Exam exam, Question question);

    boolean existsByExamAndQuestion(Exam exam, Question question);

    @Query("SELECT eq FROM ExamQuestion eq WHERE eq.exam = :exam ORDER BY eq.orderNum")
    List<ExamQuestion> findByExamOrderedByOrderNum(@Param("exam") Exam exam);

    @Query("SELECT COUNT(eq) FROM ExamQuestion eq WHERE eq.exam = :exam")
    long countByExam(@Param("exam") Exam exam);

    @Query("SELECT SUM(eq.points) FROM ExamQuestion eq WHERE eq.exam = :exam")
    Integer sumPointsByExam(@Param("exam") Exam exam);

    void deleteByExamAndQuestion(Exam exam, Question question);

    void deleteByExam(Exam exam);
}
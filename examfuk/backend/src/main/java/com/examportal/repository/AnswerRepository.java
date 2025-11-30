package com.examportal.repository;

import com.examportal.entity.Answer;
import com.examportal.entity.ExamSession;
import com.examportal.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, UUID> {

    List<Answer> findBySession(ExamSession session);

    Optional<Answer> findBySessionAndQuestion(ExamSession session, Question question);

    @Query("SELECT a FROM Answer a WHERE a.session = :session ORDER BY a.submittedAt ASC")
    List<Answer> findBySessionOrderBySubmittedAt(@Param("session") ExamSession session);

    @Query("SELECT COUNT(a) FROM Answer a WHERE a.session = :session")
    long countBySession(@Param("session") ExamSession session);

    @Query("SELECT COUNT(DISTINCT a.question) FROM Answer a WHERE a.session = :session")
    long countDistinctQuestionsBySession(@Param("session") ExamSession session);

    boolean existsBySessionAndQuestion(ExamSession session, Question question);

    void deleteBySession(ExamSession session);
}
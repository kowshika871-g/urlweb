package com.examportal.repository;

import com.examportal.entity.Question;
import com.examportal.entity.User;
import com.examportal.entity.enums.Difficulty;
import com.examportal.entity.enums.QuestionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface QuestionRepository extends JpaRepository<Question, UUID>, JpaSpecificationExecutor<Question> {

    Page<Question> findByType(QuestionType type, Pageable pageable);

    Page<Question> findByTopic(String topic, Pageable pageable);

    Page<Question> findByDifficulty(Difficulty difficulty, Pageable pageable);

    Page<Question> findByCreatedBy(User createdBy, Pageable pageable);

    @Query("SELECT q FROM Question q WHERE " +
           "(:type IS NULL OR q.type = :type) AND " +
           "(:topic IS NULL OR LOWER(q.topic) LIKE LOWER(CONCAT('%', :topic, '%'))) AND " +
           "(:difficulty IS NULL OR q.difficulty = :difficulty) AND " +
           "(:createdBy IS NULL OR q.createdBy = :createdBy)")
    Page<Question> findQuestionsWithFilters(@Param("type") QuestionType type,
                                          @Param("topic") String topic,
                                          @Param("difficulty") Difficulty difficulty,
                                          @Param("createdBy") User createdBy,
                                          Pageable pageable);

    @Query(value = "SELECT * FROM questions q WHERE " +
           "LOWER(q.content) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(q.topic) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "EXISTS (SELECT 1 FROM unnest(q.tags) tag WHERE LOWER(tag) LIKE LOWER(CONCAT('%', :searchTerm, '%')))",
           nativeQuery = true)
    Page<Question> searchQuestions(@Param("searchTerm") String searchTerm, Pageable pageable);

    @Query(value = "SELECT * FROM questions q WHERE " +
           "(:searchTerm IS NULL OR " +
           "LOWER(q.content) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(q.topic) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "EXISTS (SELECT 1 FROM unnest(q.tags) tag WHERE LOWER(tag) LIKE LOWER(CONCAT('%', :searchTerm, '%')))) AND " +
           "(:type IS NULL OR q.type = CAST(:type AS VARCHAR)) AND " +
           "(:topic IS NULL OR LOWER(q.topic) LIKE LOWER(CONCAT('%', :topic, '%'))) AND " +
           "(:difficulty IS NULL OR q.difficulty = CAST(:difficulty AS VARCHAR))",
           nativeQuery = true)
    Page<Question> searchQuestionsWithFilters(@Param("searchTerm") String searchTerm,
                                            @Param("type") String type,
                                            @Param("topic") String topic,
                                            @Param("difficulty") String difficulty,
                                            Pageable pageable);

    @Query("SELECT DISTINCT q.topic FROM Question q ORDER BY q.topic")
    List<String> findAllTopics();

    @Query("SELECT COUNT(q) FROM Question q WHERE q.type = :type")
    long countByType(@Param("type") QuestionType type);

    @Query("SELECT COUNT(q) FROM Question q WHERE q.difficulty = :difficulty")
    long countByDifficulty(@Param("difficulty") Difficulty difficulty);
}
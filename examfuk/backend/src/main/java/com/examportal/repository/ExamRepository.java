package com.examportal.repository;

import com.examportal.entity.Exam;
import com.examportal.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ExamRepository extends JpaRepository<Exam, UUID> {

    Page<Exam> findByCreatedBy(User createdBy, Pageable pageable);

    Page<Exam> findByIsActive(Boolean isActive, Pageable pageable);

    Page<Exam> findByCreatedByAndIsActive(User createdBy, Boolean isActive, Pageable pageable);

    @Query("SELECT e FROM Exam e WHERE " +
           "(:title IS NULL OR LOWER(e.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
           "(:createdBy IS NULL OR e.createdBy = :createdBy) AND " +
           "(:isActive IS NULL OR e.isActive = :isActive)")
    Page<Exam> findExamsWithFilters(@Param("title") String title,
                                  @Param("createdBy") User createdBy,
                                  @Param("isActive") Boolean isActive,
                                  Pageable pageable);

    @Query("SELECT e FROM Exam e WHERE " +
           "LOWER(e.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Exam> searchExams(@Param("searchTerm") String searchTerm, Pageable pageable);

    @Query("SELECT COUNT(e) FROM Exam e WHERE e.createdBy = :createdBy")
    long countByCreatedBy(@Param("createdBy") User createdBy);

    @Query("SELECT COUNT(e) FROM Exam e WHERE e.isActive = :isActive")
    long countByIsActive(@Param("isActive") Boolean isActive);

    @Query("SELECT e FROM Exam e JOIN FETCH e.examQuestions eq JOIN FETCH eq.question WHERE e.id = :examId")
    Exam findByIdWithQuestions(@Param("examId") UUID examId);

    List<Exam> findTop10ByOrderByCreatedAtDesc();
}
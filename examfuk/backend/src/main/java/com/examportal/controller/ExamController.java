package com.examportal.controller;

import com.examportal.dto.exam.CreateExamDTO;
import com.examportal.dto.exam.ExamResponseDTO;
import com.examportal.dto.exam.ExamSummaryDTO;
import com.examportal.dto.exam.UpdateExamDTO;
import com.examportal.service.ExamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/exams")
@RequiredArgsConstructor
@Slf4j
public class ExamController {

    private final ExamService examService;
    private final com.examportal.service.QuestionImportService questionImportService;

    @PostMapping
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<ExamResponseDTO> createExam(@Valid @RequestBody CreateExamDTO createExamDTO) {
        log.info("Creating new exam with title: {}", createExamDTO.getTitle());
        ExamResponseDTO response = examService.createExam(createExamDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Page<ExamSummaryDTO>> getAllExams(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Boolean isActive,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching exams with filters - title: {}, isActive: {}", title, isActive);
        
        Page<ExamSummaryDTO> exams;
        if (title != null || isActive != null) {
            exams = examService.getExamsWithFilters(title, isActive, pageable);
        } else {
            exams = examService.getAllExams(pageable);
        }
        
        return ResponseEntity.ok(exams);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<ExamResponseDTO> getExamById(@PathVariable UUID id) {
        log.info("Fetching exam with ID: {}", id);
        ExamResponseDTO response = examService.getExamById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<ExamResponseDTO> updateExam(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateExamDTO updateExamDTO) {
        log.info("Updating exam with ID: {}", id);
        ExamResponseDTO response = examService.updateExam(id, updateExamDTO);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Void> deleteExam(@PathVariable UUID id) {
        log.info("Deleting exam with ID: {}", id);
        examService.deleteExam(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/active")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Page<ExamSummaryDTO>> getActiveExams(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching active exams");
        Page<ExamSummaryDTO> exams = examService.getActiveExams(pageable);
        return ResponseEntity.ok(exams);
    }

    @GetMapping("/available")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<Page<ExamSummaryDTO>> getAvailableExamsForCandidate(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching available exams for candidate");
        Page<ExamSummaryDTO> exams = examService.getActiveExams(pageable);
        return ResponseEntity.ok(exams);
    }

    @GetMapping("/creator/{creatorId}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Page<ExamSummaryDTO>> getExamsByCreator(
            @PathVariable UUID creatorId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching exams created by user: {}", creatorId);
        Page<ExamSummaryDTO> exams = examService.getExamsByCreator(creatorId, pageable);
        return ResponseEntity.ok(exams);
    }

    @PostMapping("/{id}/questions")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<ExamResponseDTO> addQuestionToExam(
            @PathVariable UUID id,
            @Valid @RequestBody com.examportal.dto.exam.AddQuestionDTO addQuestionDTO) {
        log.info("Adding question {} to exam {}", addQuestionDTO.getQuestionId(), id);
        ExamResponseDTO response = examService.addQuestionToExam(
                id,
                addQuestionDTO.getQuestionId(),
                addQuestionDTO.getPoints(),
                addQuestionDTO.getOrderNum()
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{examId}/questions/{questionId}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<ExamResponseDTO> removeQuestionFromExam(
            @PathVariable UUID examId,
            @PathVariable UUID questionId) {
        log.info("Removing question {} from exam {}", questionId, examId);
        ExamResponseDTO response = examService.removeQuestionFromExam(examId, questionId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/questions/reorder")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<ExamResponseDTO> reorderExamQuestions(
            @PathVariable UUID id,
            @Valid @RequestBody com.examportal.dto.exam.ReorderQuestionsDTO reorderDTO) {
        log.info("Reordering questions for exam {}", id);
        ExamResponseDTO response = examService.reorderExamQuestions(id, reorderDTO.getQuestionOrders());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/questions/import")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> importQuestions(
            @PathVariable UUID id,
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        log.info("Importing questions for exam {} from file: {}", id, file.getOriginalFilename());
        
        try {
            int count = questionImportService.importQuestionsFromFile(id, file);
            
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("message", "Successfully imported " + count + " questions");
            response.put("count", count);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to import questions", e);
            Map<String, Object> error = new java.util.HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> toggleExamStatus(
            @PathVariable UUID id,
            @RequestBody Map<String, Boolean> statusUpdate) {
        log.info("Toggling status for exam {}", id);
        
        try {
            Boolean isActive = statusUpdate.get("isActive");
            if (isActive == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "isActive field is required"));
            }
            
            examService.updateExamStatus(id, isActive);
            
            return ResponseEntity.ok(Map.of("message", "Exam status updated successfully", "isActive", isActive));
        } catch (Exception e) {
            log.error("Failed to update exam status", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}

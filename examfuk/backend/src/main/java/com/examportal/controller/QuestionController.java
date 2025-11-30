package com.examportal.controller;

import com.examportal.dto.question.CreateQuestionDTO;
import com.examportal.dto.question.QuestionResponseDTO;
import com.examportal.dto.question.QuestionSummaryDTO;
import com.examportal.dto.question.UpdateQuestionDTO;
import com.examportal.entity.enums.Difficulty;
import com.examportal.entity.enums.QuestionType;
import com.examportal.service.QuestionSearchService;
import com.examportal.service.QuestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/questions")
@RequiredArgsConstructor
@Slf4j
public class QuestionController {

    private final QuestionService questionService;
    private final QuestionSearchService questionSearchService;

    @PostMapping
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<QuestionResponseDTO> createQuestion(@Valid @RequestBody CreateQuestionDTO createDTO) {
        try {
            QuestionResponseDTO question = questionService.createQuestion(createDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(question);
        } catch (Exception e) {
            log.error("Error creating question", e);
            throw e;
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Page<QuestionSummaryDTO>> getAllQuestions(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<QuestionSummaryDTO> questions = questionService.getAllQuestions(pageable);
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/{questionId}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<QuestionResponseDTO> getQuestion(@PathVariable UUID questionId) {
        return questionService.getQuestionById(questionId)
                .map(question -> ResponseEntity.ok(question))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{questionId}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<QuestionResponseDTO> updateQuestion(
            @PathVariable UUID questionId,
            @Valid @RequestBody UpdateQuestionDTO updateDTO) {
        try {
            QuestionResponseDTO question = questionService.updateQuestion(questionId, updateDTO);
            return ResponseEntity.ok(question);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error updating question {}", questionId, e);
            throw e;
        }
    }

    @DeleteMapping("/{questionId}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Void> deleteQuestion(@PathVariable UUID questionId) {
        try {
            questionService.deleteQuestion(questionId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error deleting question {}", questionId, e);
            throw e;
        }
    }

    @GetMapping("/filter")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Page<QuestionSummaryDTO>> filterQuestions(
            @RequestParam(required = false) QuestionType type,
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) Difficulty difficulty,
            @RequestParam(required = false) UUID createdBy,
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<QuestionSummaryDTO> questions = questionService.filterQuestions(
                type, topic, difficulty, createdBy, pageable);
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/type/{type}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Page<QuestionSummaryDTO>> getQuestionsByType(
            @PathVariable QuestionType type,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<QuestionSummaryDTO> questions = questionService.getQuestionsByType(type, pageable);
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/topic/{topic}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Page<QuestionSummaryDTO>> getQuestionsByTopic(
            @PathVariable String topic,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<QuestionSummaryDTO> questions = questionService.getQuestionsByTopic(topic, pageable);
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/difficulty/{difficulty}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Page<QuestionSummaryDTO>> getQuestionsByDifficulty(
            @PathVariable Difficulty difficulty,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<QuestionSummaryDTO> questions = questionService.getQuestionsByDifficulty(difficulty, pageable);
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/creator/{creatorId}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Page<QuestionSummaryDTO>> getQuestionsByCreator(
            @PathVariable UUID creatorId,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<QuestionSummaryDTO> questions = questionService.getQuestionsByCreator(creatorId, pageable);
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/topics")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<List<String>> getAllTopics() {
        List<String> topics = questionService.getAllTopics();
        return ResponseEntity.ok(topics);
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Page<QuestionSummaryDTO>> searchQuestions(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        
        if (q == null || q.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        Page<QuestionSummaryDTO> questions = questionService.searchQuestions(q.trim(), pageable);
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/search/advanced")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Page<QuestionSummaryDTO>> advancedSearchQuestions(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) QuestionType type,
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) Difficulty difficulty,
            @RequestParam(required = false) UUID createdBy,
            @RequestParam(required = false) List<String> tags,
            @PageableDefault(size = 20) Pageable pageable) {
        
        QuestionSearchService.SearchCriteria criteria = QuestionSearchService.SearchCriteria.builder()
                .searchTerm(q)
                .type(type)
                .topic(topic)
                .difficulty(difficulty)
                .createdBy(createdBy)
                .tags(tags);
        
        Page<QuestionSummaryDTO> questions = questionSearchService.searchWithSpecification(criteria, pageable);
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<QuestionStats> getQuestionStats() {
        QuestionStats stats = QuestionStats.builder()
                .totalQuestions(questionService.getQuestionCount())
                .multipleChoiceQuestions(questionService.getQuestionCountByType(QuestionType.MULTIPLE_CHOICE))
                .codingQuestions(questionService.getQuestionCountByType(QuestionType.CODING))
                .textQuestions(questionService.getQuestionCountByType(QuestionType.TEXT))
                .easyQuestions(questionService.getQuestionCountByDifficulty(Difficulty.EASY))
                .mediumQuestions(questionService.getQuestionCountByDifficulty(Difficulty.MEDIUM))
                .hardQuestions(questionService.getQuestionCountByDifficulty(Difficulty.HARD))
                .build();
        
        return ResponseEntity.ok(stats);
    }

    @PostMapping("/generate-ai")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<List<com.examportal.dto.question.AIGeneratedQuestionDTO>> generateQuestionsWithAI(
            @Valid @RequestBody com.examportal.dto.question.GenerateQuestionsRequestDTO request) {
        log.info("Generating {} AI questions for topic: {}", request.getCount(), request.getTopic());
        List<com.examportal.dto.question.AIGeneratedQuestionDTO> questions = questionService.generateQuestionsWithAI(request);
        return ResponseEntity.ok(questions);
    }

    @PostMapping("/save-ai-generated")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<List<QuestionResponseDTO>> saveAIGeneratedQuestions(
            @Valid @RequestBody List<com.examportal.dto.question.AIGeneratedQuestionDTO> questions) {
        log.info("Saving {} AI-generated questions", questions.size());
        List<QuestionResponseDTO> savedQuestions = questionService.saveAIGeneratedQuestions(questions);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedQuestions);
    }

    @lombok.Data
    @lombok.Builder
    public static class QuestionStats {
        private long totalQuestions;
        private long multipleChoiceQuestions;
        private long codingQuestions;
        private long textQuestions;
        private long easyQuestions;
        private long mediumQuestions;
        private long hardQuestions;
    }
}
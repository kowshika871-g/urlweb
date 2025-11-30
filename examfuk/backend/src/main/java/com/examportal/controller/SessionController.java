package com.examportal.controller;

import com.examportal.dto.exam.ExamResponseDTO;
import com.examportal.dto.result.ExamResultDTO;
import com.examportal.entity.*;
import com.examportal.entity.enums.AssignmentStatus;
import com.examportal.entity.enums.SessionStatus;
import com.examportal.repository.*;
import com.examportal.security.AuthorizationService;
import com.examportal.service.ExamResultService;
import com.examportal.service.ExamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/sessions")
@RequiredArgsConstructor
@Slf4j
public class SessionController {

    private final ExamService examService;
    private final ExamResultService examResultService;
    private final ExamSessionRepository examSessionRepository;
    private final ExamRepository examRepository;
    private final AssignmentRepository assignmentRepository;
    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final AuthorizationService authorizationService;

    @PostMapping("/start")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<Map<String, Object>> startExamSession(@RequestBody Map<String, String> request) {
        String examId = request.get("examId");
        log.info("Starting exam session for exam: {}", examId);
        
        try {
            ExamResponseDTO exam = examService.getExamById(UUID.fromString(examId));
            
            if (!exam.getIsActive()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Exam is not active"));
            }
            
            User currentUser = authorizationService.getCurrentUser();
            Exam examEntity = examRepository.findById(UUID.fromString(examId))
                    .orElseThrow(() -> new RuntimeException("Exam not found"));
            
            // Create an assignment for this exam session
            Assignment assignment = new Assignment();
            assignment.setExam(examEntity);
            assignment.setCandidate(currentUser);
            assignment.setAssignedBy(currentUser); // Self-assigned for direct exam taking
            assignment.setAccessToken(UUID.randomUUID().toString());
            assignment.setDeadline(LocalDateTime.now().plusDays(30)); // 30 days deadline
            assignment.setStatus(AssignmentStatus.IN_PROGRESS);
            assignment = assignmentRepository.save(assignment);
            
            // Create exam session
            ExamSession session = new ExamSession();
            session.setExam(examEntity);
            session.setCandidate(currentUser);
            session.setAssignment(assignment);
            session.setStartTime(LocalDateTime.now());
            session.setStatus(SessionStatus.ACTIVE);
            
            session = examSessionRepository.save(session);
            
            log.info("Created exam session {} for user {} on exam {}", session.getId(), currentUser.getEmail(), examId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", session.getId().toString());
            response.put("exam", exam);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to start exam session for exam: {}", examId, e);
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{sessionId}/answer")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<Map<String, String>> saveAnswer(
            @PathVariable String sessionId,
            @RequestBody Map<String, String> request) {
        log.info("Saving answer for session: {}", sessionId);
        
        try {
            ExamSession session = examSessionRepository.findById(UUID.fromString(sessionId))
                    .orElseThrow(() -> new RuntimeException("Session not found"));
            
            Question question = questionRepository.findById(UUID.fromString(request.get("questionId")))
                    .orElseThrow(() -> new RuntimeException("Question not found"));
            
            // Check if answer already exists
            Answer answer = answerRepository.findBySessionAndQuestion(session, question)
                    .orElse(new Answer());
            
            answer.setSession(session);
            answer.setQuestion(question);
            answer.setAnswer(request.get("answer"));
            
            answerRepository.save(answer);
            
            return ResponseEntity.ok(Map.of("status", "saved"));
        } catch (Exception e) {
            log.error("Failed to save answer", e);
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }

    @PostMapping("/{sessionId}/submit")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<Map<String, Object>> submitExam(@PathVariable String sessionId) {
        log.info("Submitting exam for session: {}", sessionId);
        
        try {
            ExamSession session = examSessionRepository.findById(UUID.fromString(sessionId))
                    .orElseThrow(() -> new RuntimeException("Session not found"));
            
            session.setEndTime(LocalDateTime.now());
            session.setStatus(SessionStatus.SUBMITTED);
            examSessionRepository.save(session);
            
            // Grade the exam
            ExamResultDTO result = examResultService.gradeExam(UUID.fromString(sessionId));
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "submitted");
            response.put("resultId", result.getId().toString());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to submit exam", e);
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }
}

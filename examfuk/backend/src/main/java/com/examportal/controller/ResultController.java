package com.examportal.controller;

import com.examportal.dto.result.ExamResultDTO;
import com.examportal.dto.result.ExamResultSummaryDTO;
import com.examportal.service.ExamResultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/results")
@RequiredArgsConstructor
@Slf4j
public class ResultController {

    private final ExamResultService examResultService;

    @GetMapping
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Page<ExamResultSummaryDTO>> getAllResults(
            @PageableDefault(size = 20, sort = "gradedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching all exam results");
        Page<ExamResultSummaryDTO> results = examResultService.getAllResults(pageable);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN') or hasRole('CANDIDATE')")
    public ResponseEntity<ExamResultDTO> getResultById(@PathVariable UUID id) {
        log.info("Fetching result with ID: {}", id);
        ExamResultDTO result = examResultService.getResultById(id);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/exam/{examId}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Page<ExamResultSummaryDTO>> getResultsByExam(
            @PathVariable UUID examId,
            @PageableDefault(size = 20, sort = "percentage", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching results for exam: {}", examId);
        Page<ExamResultSummaryDTO> results = examResultService.getResultsByExam(examId, pageable);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/my-results")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<Page<ExamResultSummaryDTO>> getMyResults(
            @PageableDefault(size = 20, sort = "gradedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching results for current candidate");
        Page<ExamResultSummaryDTO> results = examResultService.getMyResults(pageable);
        return ResponseEntity.ok(results);
    }
}

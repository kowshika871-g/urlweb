package com.examportal.controller;

import com.examportal.dto.assignment.AssignmentResponseDTO;
import com.examportal.dto.assignment.CreateAssignmentDTO;
import com.examportal.entity.enums.AssignmentStatus;
import com.examportal.service.AssignmentService;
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

import java.util.UUID;

@RestController
@RequestMapping("/assignments")
@RequiredArgsConstructor
@Slf4j
public class AssignmentController {

    private final AssignmentService assignmentService;

    @PostMapping
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<AssignmentResponseDTO> createAssignment(@Valid @RequestBody CreateAssignmentDTO createAssignmentDTO) {
        log.info("Creating assignment for exam {} to candidate {}", 
                createAssignmentDTO.getExamId(), createAssignmentDTO.getCandidateId());
        AssignmentResponseDTO response = assignmentService.createAssignment(createAssignmentDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Page<AssignmentResponseDTO>> getAllAssignments(
            @RequestParam(required = false) UUID candidateId,
            @RequestParam(required = false) UUID examId,
            @RequestParam(required = false) UUID assignedById,
            @RequestParam(required = false) AssignmentStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching assignments with filters");
        
        Page<AssignmentResponseDTO> assignments;
        if (candidateId != null || examId != null || assignedById != null || status != null) {
            assignments = assignmentService.getAssignmentsWithFilters(candidateId, examId, assignedById, status, pageable);
        } else {
            assignments = assignmentService.getAllAssignments(pageable);
        }
        
        return ResponseEntity.ok(assignments);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<AssignmentResponseDTO> getAssignmentById(@PathVariable UUID id) {
        log.info("Fetching assignment with ID: {}", id);
        AssignmentResponseDTO response = assignmentService.getAssignmentById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/validate/{accessToken}")
    public ResponseEntity<AssignmentResponseDTO> validateAccessToken(@PathVariable String accessToken) {
        log.info("Validating access token");
        AssignmentResponseDTO response = assignmentService.validateAccessToken(accessToken);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/candidate/{candidateId}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN') or @authService.isOwner(#candidateId)")
    public ResponseEntity<Page<AssignmentResponseDTO>> getCandidateAssignments(
            @PathVariable UUID candidateId,
            @PageableDefault(size = 20, sort = "deadline", direction = Sort.Direction.ASC) Pageable pageable) {
        log.info("Fetching assignments for candidate: {}", candidateId);
        Page<AssignmentResponseDTO> assignments = assignmentService.getCandidateAssignments(candidateId, pageable);
        return ResponseEntity.ok(assignments);
    }

    @GetMapping("/exam/{examId}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Page<AssignmentResponseDTO>> getExamAssignments(
            @PathVariable UUID examId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching assignments for exam: {}", examId);
        Page<AssignmentResponseDTO> assignments = assignmentService.getExamAssignments(examId, pageable);
        return ResponseEntity.ok(assignments);
    }
}

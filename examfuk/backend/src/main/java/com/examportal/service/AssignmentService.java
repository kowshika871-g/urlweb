package com.examportal.service;

import com.examportal.dto.assignment.AssignmentResponseDTO;
import com.examportal.dto.assignment.CreateAssignmentDTO;
import com.examportal.entity.Assignment;
import com.examportal.entity.Exam;
import com.examportal.entity.User;
import com.examportal.entity.enums.AssignmentStatus;
import com.examportal.repository.AssignmentRepository;
import com.examportal.repository.ExamRepository;
import com.examportal.repository.UserRepository;
import com.examportal.security.AuthorizationService;
import com.examportal.util.TokenGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final ExamRepository examRepository;
    private final UserRepository userRepository;
    private final AuthorizationService authorizationService;
    private final EmailService emailService;

    public AssignmentResponseDTO createAssignment(CreateAssignmentDTO createAssignmentDTO) {
        User currentUser = authorizationService.getCurrentUser();
        
        Exam exam = examRepository.findById(createAssignmentDTO.getExamId())
                .orElseThrow(() -> new RuntimeException("Exam not found with ID: " + createAssignmentDTO.getExamId()));
        
        // Validate exam is active
        if (!exam.getIsActive()) {
            throw new RuntimeException("Cannot assign inactive exam");
        }
        
        User candidate = userRepository.findById(createAssignmentDTO.getCandidateId())
                .orElseThrow(() -> new RuntimeException("Candidate not found with ID: " + createAssignmentDTO.getCandidateId()));
        
        // Check if assignment already exists
        if (assignmentRepository.existsByExamAndCandidate(exam, candidate)) {
            throw new RuntimeException("Exam already assigned to this candidate");
        }
        
        // Generate unique access token
        String accessToken = TokenGenerator.generateAccessToken();
        
        Assignment assignment = new Assignment();
        assignment.setExam(exam);
        assignment.setCandidate(candidate);
        assignment.setAssignedBy(currentUser);
        assignment.setAccessToken(accessToken);
        assignment.setDeadline(createAssignmentDTO.getDeadline());
        assignment.setStatus(AssignmentStatus.PENDING);
        
        Assignment savedAssignment = assignmentRepository.save(assignment);
        log.info("Created assignment {} for candidate {} to exam {}", savedAssignment.getId(), candidate.getEmail(), exam.getTitle());
        
        // Send email notification asynchronously
        try {
            emailService.sendExamAssignmentEmail(savedAssignment);
        } catch (Exception e) {
            log.error("Failed to send assignment email, but assignment was created successfully", e);
            // Don't fail the assignment creation if email fails
        }
        
        return mapToResponseDTO(savedAssignment);
    }

    @Transactional(readOnly = true)
    public Page<AssignmentResponseDTO> getAllAssignments(Pageable pageable) {
        return assignmentRepository.findAll(pageable)
                .map(this::mapToResponseDTO);
    }

    @Transactional(readOnly = true)
    public Page<AssignmentResponseDTO> getAssignmentsWithFilters(
            UUID candidateId, UUID examId, UUID assignedById, AssignmentStatus status, Pageable pageable) {
        
        User candidate = candidateId != null ? userRepository.findById(candidateId).orElse(null) : null;
        Exam exam = examId != null ? examRepository.findById(examId).orElse(null) : null;
        User assignedBy = assignedById != null ? userRepository.findById(assignedById).orElse(null) : null;
        
        return assignmentRepository.findAssignmentsWithFilters(candidate, exam, assignedBy, status, pageable)
                .map(this::mapToResponseDTO);
    }

    @Transactional(readOnly = true)
    public AssignmentResponseDTO getAssignmentById(UUID assignmentId) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found with ID: " + assignmentId));
        
        return mapToResponseDTO(assignment);
    }

    @Transactional(readOnly = true)
    public AssignmentResponseDTO validateAccessToken(String accessToken) {
        Assignment assignment = assignmentRepository.findByAccessToken(accessToken)
                .orElseThrow(() -> new RuntimeException("Invalid access token"));
        
        // Check if assignment is expired
        if (assignment.isExpired()) {
            throw new RuntimeException("Assignment has expired");
        }
        
        // Check if assignment is already completed
        if (assignment.getStatus() == AssignmentStatus.COMPLETED) {
            throw new RuntimeException("Assignment already completed");
        }
        
        return mapToResponseDTO(assignment);
    }

    @Transactional(readOnly = true)
    public Page<AssignmentResponseDTO> getCandidateAssignments(UUID candidateId, Pageable pageable) {
        User candidate = userRepository.findById(candidateId)
                .orElseThrow(() -> new RuntimeException("Candidate not found with ID: " + candidateId));
        
        return assignmentRepository.findByCandidate(candidate, pageable)
                .map(this::mapToResponseDTO);
    }

    @Transactional(readOnly = true)
    public Page<AssignmentResponseDTO> getExamAssignments(UUID examId, Pageable pageable) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found with ID: " + examId));
        
        return assignmentRepository.findByExam(exam, pageable)
                .map(this::mapToResponseDTO);
    }

    public void updateAssignmentStatus(UUID assignmentId, AssignmentStatus status) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found with ID: " + assignmentId));
        
        assignment.setStatus(status);
        assignmentRepository.save(assignment);
        log.info("Updated assignment {} status to {}", assignmentId, status);
    }

    @Scheduled(fixedRate = 300000) // Run every 5 minutes
    public void markExpiredAssignments() {
        List<Assignment> expiredAssignments = assignmentRepository.findExpiredAssignments(LocalDateTime.now());
        
        for (Assignment assignment : expiredAssignments) {
            assignment.setStatus(AssignmentStatus.EXPIRED);
            assignmentRepository.save(assignment);
            log.info("Marked assignment {} as expired", assignment.getId());
        }
        
        if (!expiredAssignments.isEmpty()) {
            log.info("Marked {} assignments as expired", expiredAssignments.size());
        }
    }

    private AssignmentResponseDTO mapToResponseDTO(Assignment assignment) {
        AssignmentResponseDTO.ExamInfo examInfo = AssignmentResponseDTO.ExamInfo.builder()
                .id(assignment.getExam().getId())
                .title(assignment.getExam().getTitle())
                .description(assignment.getExam().getDescription())
                .duration(assignment.getExam().getDuration())
                .passingScore(assignment.getExam().getPassingScore())
                .questionCount(assignment.getExam().getExamQuestions().size())
                .build();
        
        AssignmentResponseDTO.CandidateInfo candidateInfo = AssignmentResponseDTO.CandidateInfo.builder()
                .id(assignment.getCandidate().getId())
                .firstName(assignment.getCandidate().getFirstName())
                .lastName(assignment.getCandidate().getLastName())
                .email(assignment.getCandidate().getEmail())
                .build();
        
        AssignmentResponseDTO.RecruiterInfo recruiterInfo = AssignmentResponseDTO.RecruiterInfo.builder()
                .id(assignment.getAssignedBy().getId())
                .firstName(assignment.getAssignedBy().getFirstName())
                .lastName(assignment.getAssignedBy().getLastName())
                .email(assignment.getAssignedBy().getEmail())
                .build();
        
        return AssignmentResponseDTO.builder()
                .id(assignment.getId())
                .exam(examInfo)
                .candidate(candidateInfo)
                .assignedBy(recruiterInfo)
                .accessToken(assignment.getAccessToken())
                .deadline(assignment.getDeadline())
                .status(assignment.getStatus())
                .isExpired(assignment.isExpired())
                .isActive(assignment.isActive())
                .createdAt(assignment.getCreatedAt())
                .build();
    }
}

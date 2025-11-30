package com.examportal.service;

import com.examportal.dto.exam.CreateExamDTO;
import com.examportal.dto.exam.ExamResponseDTO;
import com.examportal.dto.exam.ExamSummaryDTO;
import com.examportal.dto.exam.ReorderQuestionsDTO;
import com.examportal.dto.exam.UpdateExamDTO;
import com.examportal.entity.Exam;
import com.examportal.entity.ExamQuestion;
import com.examportal.entity.Question;
import com.examportal.entity.User;
import com.examportal.repository.AssignmentRepository;
import com.examportal.repository.ExamQuestionRepository;
import com.examportal.repository.ExamRepository;
import com.examportal.repository.QuestionRepository;
import com.examportal.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ExamService {

    private final ExamRepository examRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final QuestionRepository questionRepository;
    private final AssignmentRepository assignmentRepository;
    private final AuthorizationService authorizationService;

    @CacheEvict(value = "exams", allEntries = true)
    public ExamResponseDTO createExam(CreateExamDTO createExamDTO) {
        User currentUser = authorizationService.getCurrentUser();
        
        Exam exam = new Exam();
        exam.setTitle(createExamDTO.getTitle());
        exam.setDescription(createExamDTO.getDescription());
        exam.setDuration(createExamDTO.getDuration());
        exam.setPassingScore(createExamDTO.getPassingScore());
        exam.setCreatedBy(currentUser);
        exam.setIsActive(false); // Exam is inactive until questions are added
        
        Exam savedExam = examRepository.save(exam);
        log.info("Created new exam with ID: {} by user: {}", savedExam.getId(), currentUser.getEmail());
        
        return mapToResponseDTO(savedExam);
    }

    @Cacheable(value = "exams", key = "#pageable.pageNumber + '-' + #pageable.pageSize")
    @Transactional(readOnly = true)
    public Page<ExamSummaryDTO> getAllExams(Pageable pageable) {
        return examRepository.findAll(pageable)
                .map(this::mapToSummaryDTO);
    }

    @Cacheable(value = "exams", key = "'search-' + #title + '-' + #isActive + '-' + #pageable.pageNumber")
    @Transactional(readOnly = true)
    public Page<ExamSummaryDTO> getExamsWithFilters(String title, Boolean isActive, Pageable pageable) {
        User currentUser = authorizationService.getCurrentUser();
        
        return examRepository.findExamsWithFilters(title, currentUser, isActive, pageable)
                .map(this::mapToSummaryDTO);
    }

    @Cacheable(value = "exams", key = "'exam-' + #examId")
    @Transactional(readOnly = true)
    public ExamResponseDTO getExamById(UUID examId) {
        Exam exam = examRepository.findByIdWithQuestions(examId);
        if (exam == null) {
            throw new RuntimeException("Exam not found with ID: " + examId);
        }
        
        return mapToResponseDTO(exam);
    }

    @CacheEvict(value = "exams", allEntries = true)
    public ExamResponseDTO updateExam(UUID examId, UpdateExamDTO updateExamDTO) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found with ID: " + examId));
        
        // Check if exam has assignments
        long assignmentCount = assignmentRepository.countByExam(exam);
        
        // If exam has assignments, only allow isActive status changes
        if (assignmentCount > 0) {
            boolean isOnlyStatusChange = updateExamDTO.getIsActive() != null &&
                                        updateExamDTO.getTitle() == null &&
                                        updateExamDTO.getDescription() == null &&
                                        updateExamDTO.getDuration() == null &&
                                        updateExamDTO.getPassingScore() == null;
            
            if (!isOnlyStatusChange) {
                throw new RuntimeException("Cannot update exam details that has been assigned to candidates. Only status changes are allowed.");
            }
        }
        
        if (updateExamDTO.getTitle() != null) {
            exam.setTitle(updateExamDTO.getTitle());
        }
        if (updateExamDTO.getDescription() != null) {
            exam.setDescription(updateExamDTO.getDescription());
        }
        if (updateExamDTO.getDuration() != null) {
            exam.setDuration(updateExamDTO.getDuration());
        }
        if (updateExamDTO.getPassingScore() != null) {
            exam.setPassingScore(updateExamDTO.getPassingScore());
        }
        if (updateExamDTO.getIsActive() != null) {
            // Validate exam has at least one question before activating
            if (updateExamDTO.getIsActive() && exam.getExamQuestions().isEmpty()) {
                throw new RuntimeException("Cannot activate exam without questions");
            }
            exam.setIsActive(updateExamDTO.getIsActive());
        }
        
        Exam updatedExam = examRepository.save(exam);
        log.info("Updated exam with ID: {}", examId);
        
        return mapToResponseDTO(updatedExam);
    }

    @CacheEvict(value = "exams", allEntries = true)
    public void deleteExam(UUID examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found with ID: " + examId));
        
        // Check if exam has assignments
        long assignmentCount = assignmentRepository.countByExam(exam);
        if (assignmentCount > 0) {
            throw new RuntimeException("Cannot delete exam that has been assigned to candidates");
        }
        
        examRepository.delete(exam);
        log.info("Deleted exam with ID: {}", examId);
    }

    @Transactional(readOnly = true)
    public Page<ExamSummaryDTO> getExamsByCreator(UUID creatorId, Pageable pageable) {
        User creator = new User();
        creator.setId(creatorId);
        
        return examRepository.findByCreatedBy(creator, pageable)
                .map(this::mapToSummaryDTO);
    }

    @Transactional(readOnly = true)
    public Page<ExamSummaryDTO> getActiveExams(Pageable pageable) {
        return examRepository.findByIsActive(true, pageable)
                .map(this::mapToSummaryDTO);
    }

    @CacheEvict(value = "exams", allEntries = true)
    public ExamResponseDTO updateExamStatus(UUID examId, Boolean isActive) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found with ID: " + examId));
        
        // Validate exam has at least one question before activating
        if (isActive && exam.getExamQuestions().isEmpty()) {
            throw new RuntimeException("Cannot activate exam without questions");
        }
        
        exam.setIsActive(isActive);
        Exam updatedExam = examRepository.save(exam);
        log.info("Updated exam status for ID: {} to {}", examId, isActive);
        
        return mapToResponseDTO(updatedExam);
    }

    private ExamResponseDTO mapToResponseDTO(Exam exam) {
        List<ExamResponseDTO.ExamQuestionInfo> questionInfos = exam.getExamQuestions().stream()
                .map(eq -> ExamResponseDTO.ExamQuestionInfo.builder()
                        .id(eq.getId())
                        .questionId(eq.getQuestion().getId())
                        .questionContent(eq.getQuestion().getContent())
                        .content(eq.getQuestion().getContent())
                        .questionType(eq.getQuestion().getType().name())
                        .topic(eq.getQuestion().getTopic())
                        .difficulty(eq.getQuestion().getDifficulty().name())
                        .orderNum(eq.getOrderNum())
                        .points(eq.getPoints())
                        .options(eq.getQuestion().getOptions())
                        .build())
                .collect(Collectors.toList());
        
        ExamResponseDTO.CreatedByInfo createdByInfo = null;
        if (exam.getCreatedBy() != null) {
            createdByInfo = ExamResponseDTO.CreatedByInfo.builder()
                    .id(exam.getCreatedBy().getId())
                    .firstName(exam.getCreatedBy().getFirstName())
                    .lastName(exam.getCreatedBy().getLastName())
                    .email(exam.getCreatedBy().getEmail())
                    .build();
        }
        
        return ExamResponseDTO.builder()
                .id(exam.getId())
                .title(exam.getTitle())
                .description(exam.getDescription())
                .duration(exam.getDuration())
                .passingScore(exam.getPassingScore())
                .isActive(exam.getIsActive())
                .totalPoints(exam.getTotalPoints())
                .questionCount(exam.getExamQuestions().size())
                .questions(questionInfos)
                .createdBy(createdByInfo)
                .createdAt(exam.getCreatedAt())
                .updatedAt(exam.getUpdatedAt())
                .build();
    }

    private ExamSummaryDTO mapToSummaryDTO(Exam exam) {
        String createdByName = exam.getCreatedBy() != null 
                ? exam.getCreatedBy().getFirstName() + " " + exam.getCreatedBy().getLastName()
                : "Unknown";
        
        return ExamSummaryDTO.builder()
                .id(exam.getId())
                .title(exam.getTitle())
                .description(exam.getDescription())
                .duration(exam.getDuration())
                .passingScore(exam.getPassingScore())
                .isActive(exam.getIsActive())
                .questionCount(exam.getExamQuestions().size())
                .totalPoints(exam.getTotalPoints())
                .createdByName(createdByName)
                .createdAt(exam.getCreatedAt())
                .updatedAt(exam.getUpdatedAt())
                .build();
    }
    
@CacheEvict(value = "exams", allEntries = true)
    public ExamResponseDTO addQuestionToExam(UUID examId, UUID questionId, Integer points, Integer orderNum) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found with ID: " + examId));
        
        // Check if exam has assignments
        long assignmentCount = assignmentRepository.countByExam(exam);
        if (assignmentCount > 0) {
            throw new RuntimeException("Cannot modify exam that has been assigned to candidates");
        }
        
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found with ID: " + questionId));
        
        // Check if question already exists in exam
        if (examQuestionRepository.existsByExamAndQuestion(exam, question)) {
            throw new RuntimeException("Question already exists in this exam");
        }
        
        ExamQuestion examQuestion = new ExamQuestion();
        examQuestion.setExam(exam);
        examQuestion.setQuestion(question);
        examQuestion.setPoints(points);
        examQuestion.setOrderNum(orderNum);
        
        examQuestionRepository.save(examQuestion);
        log.info("Added question {} to exam {} with {} points at order {}", questionId, examId, points, orderNum);
        
        return getExamById(examId);
    }

    @CacheEvict(value = "exams", allEntries = true)
    public ExamResponseDTO removeQuestionFromExam(UUID examId, UUID questionId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found with ID: " + examId));
        
        // Check if exam has assignments
        long assignmentCount = assignmentRepository.countByExam(exam);
        if (assignmentCount > 0) {
            throw new RuntimeException("Cannot modify exam that has been assigned to candidates");
        }
        
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found with ID: " + questionId));
        
        examQuestionRepository.deleteByExamAndQuestion(exam, question);
        log.info("Removed question {} from exam {}", questionId, examId);
        
        return getExamById(examId);
    }

    @CacheEvict(value = "exams", allEntries = true)
    public ExamResponseDTO reorderExamQuestions(UUID examId, List<ReorderQuestionsDTO.QuestionOrder> questionOrders) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found with ID: " + examId));
        
        // Check if exam has assignments
        long assignmentCount = assignmentRepository.countByExam(exam);
        if (assignmentCount > 0) {
            throw new RuntimeException("Cannot modify exam that has been assigned to candidates");
        }
        
        // Update order numbers for each exam question
        for (ReorderQuestionsDTO.QuestionOrder order : questionOrders) {
            ExamQuestion examQuestion = examQuestionRepository.findById(order.getExamQuestionId())
                    .orElseThrow(() -> new RuntimeException("ExamQuestion not found with ID: " + order.getExamQuestionId()));
            
            if (!examQuestion.getExam().getId().equals(examId)) {
                throw new RuntimeException("ExamQuestion does not belong to this exam");
            }
            
            examQuestion.setOrderNum(order.getOrderNum());
            examQuestionRepository.save(examQuestion);
        }
        
        log.info("Reordered questions for exam {}", examId);
        
        return getExamById(examId);
    }
}

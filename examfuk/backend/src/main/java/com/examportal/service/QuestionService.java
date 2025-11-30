package com.examportal.service;

import com.examportal.dto.question.CreateQuestionDTO;
import com.examportal.dto.question.QuestionResponseDTO;
import com.examportal.dto.question.QuestionSummaryDTO;
import com.examportal.dto.question.UpdateQuestionDTO;
import com.examportal.entity.Question;
import com.examportal.entity.User;
import com.examportal.entity.enums.Difficulty;
import com.examportal.entity.enums.QuestionType;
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

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@Transactional
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final AuthorizationService authorizationService;
    private final GeminiAIService geminiAIService;

    public QuestionService(QuestionRepository questionRepository, 
                          AuthorizationService authorizationService,
                          GeminiAIService geminiAIService) {
        this.questionRepository = questionRepository;
        this.authorizationService = authorizationService;
        this.geminiAIService = geminiAIService;
    }

    public QuestionResponseDTO createQuestion(CreateQuestionDTO createDTO) {
        // Validate the question data
        createDTO.validate();

        User currentUser = authorizationService.getCurrentUser();
        if (currentUser == null) {
            throw new IllegalStateException("User must be authenticated to create questions");
        }

        Question question = new Question();
        question.setType(createDTO.getType());
        question.setTopic(createDTO.getTopic());
        question.setDifficulty(createDTO.getDifficulty());
        question.setTags(createDTO.getTags() != null ? createDTO.getTags().toArray(new String[0]) : new String[0]);
        question.setContent(createDTO.getContent());
        question.setOptions(createDTO.getOptions());
        question.setCorrectAnswer(createDTO.getCorrectAnswer());
        question.setTestCases(createDTO.getTestCases());
        question.setSampleSolution(createDTO.getSampleSolution());
        question.setCreatedBy(currentUser);

        Question savedQuestion = questionRepository.save(question);
        log.info("Created question with id: {} by user: {}", savedQuestion.getId(), currentUser.getEmail());

        return convertToResponseDTO(savedQuestion);
    }

    @Transactional(readOnly = true)
    public Optional<QuestionResponseDTO> getQuestionById(UUID questionId) {
        return questionRepository.findById(questionId)
                .map(this::convertToResponseDTO);
    }

    @Transactional(readOnly = true)
    // @Cacheable(value = "questions", key = "#pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<QuestionSummaryDTO> getAllQuestions(Pageable pageable) {
        return questionRepository.findAll(pageable)
                .map(this::convertToSummaryDTO);
    }

    @Transactional(readOnly = true)
    public Page<QuestionSummaryDTO> getQuestionsByType(QuestionType type, Pageable pageable) {
        return questionRepository.findByType(type, pageable)
                .map(this::convertToSummaryDTO);
    }

    @Transactional(readOnly = true)
    public Page<QuestionSummaryDTO> getQuestionsByTopic(String topic, Pageable pageable) {
        return questionRepository.findByTopic(topic, pageable)
                .map(this::convertToSummaryDTO);
    }

    @Transactional(readOnly = true)
    public Page<QuestionSummaryDTO> getQuestionsByDifficulty(Difficulty difficulty, Pageable pageable) {
        return questionRepository.findByDifficulty(difficulty, pageable)
                .map(this::convertToSummaryDTO);
    }

    @Transactional(readOnly = true)
    public Page<QuestionSummaryDTO> getQuestionsByCreator(UUID creatorId, Pageable pageable) {
        User creator = new User();
        creator.setId(creatorId);
        return questionRepository.findByCreatedBy(creator, pageable)
                .map(this::convertToSummaryDTO);
    }

    @CacheEvict(value = "questions", allEntries = true)
    public QuestionResponseDTO updateQuestion(UUID questionId, UpdateQuestionDTO updateDTO) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Question not found with id: " + questionId));

        User currentUser = authorizationService.getCurrentUser();
        if (currentUser == null) {
            throw new IllegalStateException("User must be authenticated to update questions");
        }

        // Check if user can update this question (creator or admin)
        if (!question.getCreatedBy().getId().equals(currentUser.getId()) && 
            !authorizationService.isAdmin()) {
            throw new IllegalArgumentException("You can only update questions you created");
        }

        // Validate the update data
        updateDTO.validate();

        // Update fields if provided
        if (updateDTO.getType() != null) {
            question.setType(updateDTO.getType());
        }
        if (updateDTO.getTopic() != null) {
            question.setTopic(updateDTO.getTopic());
        }
        if (updateDTO.getDifficulty() != null) {
            question.setDifficulty(updateDTO.getDifficulty());
        }
        if (updateDTO.getTags() != null) {
            question.setTags(updateDTO.getTags().toArray(new String[0]));
        }
        if (updateDTO.getContent() != null) {
            question.setContent(updateDTO.getContent());
        }
        if (updateDTO.getOptions() != null) {
            question.setOptions(updateDTO.getOptions());
        }
        if (updateDTO.getCorrectAnswer() != null) {
            question.setCorrectAnswer(updateDTO.getCorrectAnswer());
        }
        if (updateDTO.getTestCases() != null) {
            question.setTestCases(updateDTO.getTestCases());
        }
        if (updateDTO.getSampleSolution() != null) {
            question.setSampleSolution(updateDTO.getSampleSolution());
        }

        Question updatedQuestion = questionRepository.save(question);
        log.info("Updated question with id: {} by user: {}", questionId, currentUser.getEmail());

        return convertToResponseDTO(updatedQuestion);
    }

    @CacheEvict(value = "questions", allEntries = true)
    public void deleteQuestion(UUID questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Question not found with id: " + questionId));

        User currentUser = authorizationService.getCurrentUser();
        if (currentUser == null) {
            throw new IllegalStateException("User must be authenticated to delete questions");
        }

        // Check if user can delete this question (creator or admin)
        if (!question.getCreatedBy().getId().equals(currentUser.getId()) && 
            !authorizationService.isAdmin()) {
            throw new IllegalArgumentException("You can only delete questions you created");
        }

        questionRepository.delete(question);
        log.info("Deleted question with id: {} by user: {}", questionId, currentUser.getEmail());
    }

    @Transactional(readOnly = true)
    public Page<QuestionSummaryDTO> filterQuestions(QuestionType type, String topic, 
                                                   Difficulty difficulty, UUID createdBy, 
                                                   Pageable pageable) {
        User creator = createdBy != null ? new User() : null;
        if (creator != null) {
            creator.setId(createdBy);
        }

        return questionRepository.findQuestionsWithFilters(type, topic, difficulty, creator, pageable)
                .map(this::convertToSummaryDTO);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "question-topics")
    public List<String> getAllTopics() {
        return questionRepository.findAllTopics();
    }

    @Transactional(readOnly = true)
    public long getQuestionCount() {
        return questionRepository.count();
    }

    @Transactional(readOnly = true)
    public long getQuestionCountByType(QuestionType type) {
        return questionRepository.countByType(type);
    }

    @Transactional(readOnly = true)
    public long getQuestionCountByDifficulty(Difficulty difficulty) {
        return questionRepository.countByDifficulty(difficulty);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "question-search", key = "#searchTerm + '_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<QuestionSummaryDTO> searchQuestions(String searchTerm, Pageable pageable) {
        return questionRepository.searchQuestions(searchTerm, pageable)
                .map(this::convertToSummaryDTO);
    }

    @Transactional(readOnly = true)
    public Page<QuestionSummaryDTO> searchQuestionsWithFilters(String searchTerm, QuestionType type, 
                                                              String topic, Difficulty difficulty, 
                                                              Pageable pageable) {
        String typeStr = type != null ? type.name() : null;
        String difficultyStr = difficulty != null ? difficulty.name() : null;
        return questionRepository.searchQuestionsWithFilters(searchTerm, typeStr, topic, difficultyStr, pageable)
                .map(this::convertToSummaryDTO);
    }

    private QuestionResponseDTO convertToResponseDTO(Question question) {
        return QuestionResponseDTO.builder()
                .id(question.getId())
                .type(question.getType())
                .topic(question.getTopic())
                .difficulty(question.getDifficulty())
                .tags(question.getTags() != null ? Arrays.asList(question.getTags()) : List.of())
                .content(question.getContent())
                .options(question.getOptions())
                .correctAnswer(question.getCorrectAnswer())
                .testCases(question.getTestCases())
                .sampleSolution(question.getSampleSolution())
                .createdBy(QuestionResponseDTO.CreatedByInfo.builder()
                        .id(question.getCreatedBy().getId())
                        .firstName(question.getCreatedBy().getFirstName())
                        .lastName(question.getCreatedBy().getLastName())
                        .email(question.getCreatedBy().getEmail())
                        .build())
                .createdAt(question.getCreatedAt())
                .updatedAt(question.getUpdatedAt())
                .build();
    }

    private QuestionSummaryDTO convertToSummaryDTO(Question question) {
        String contentPreview = question.getContent().length() > 200 
            ? question.getContent().substring(0, 200) + "..." 
            : question.getContent();

        return QuestionSummaryDTO.builder()
                .id(question.getId())
                .type(question.getType())
                .topic(question.getTopic())
                .difficulty(question.getDifficulty())
                .tags(question.getTags() != null ? Arrays.asList(question.getTags()) : List.of())
                .contentPreview(contentPreview)
                .createdByName(question.getCreatedBy().getFullName())
                .createdAt(question.getCreatedAt())
                .updatedAt(question.getUpdatedAt())
                .build();
    }

    // AI-powered question generation methods
    public List<com.examportal.dto.question.AIGeneratedQuestionDTO> generateQuestionsWithAI(
            com.examportal.dto.question.GenerateQuestionsRequestDTO request) {
        if (geminiAIService == null) {
            throw new RuntimeException("Gemini AI service is not configured");
        }
        return geminiAIService.generateQuestions(request);
    }

    @CacheEvict(value = "questions", allEntries = true)
    public List<QuestionResponseDTO> saveAIGeneratedQuestions(
            List<com.examportal.dto.question.AIGeneratedQuestionDTO> aiQuestions) {
        User currentUser = authorizationService.getCurrentUser();
        if (currentUser == null) {
            throw new IllegalStateException("User must be authenticated to save questions");
        }

        List<QuestionResponseDTO> savedQuestions = new java.util.ArrayList<>();

        for (com.examportal.dto.question.AIGeneratedQuestionDTO aiQuestion : aiQuestions) {
            Question question = new Question();
            question.setType(aiQuestion.getType());
            question.setTopic(aiQuestion.getTopic());
            question.setDifficulty(aiQuestion.getDifficulty());
            question.setTags(aiQuestion.getTags() != null ? aiQuestion.getTags() : new String[0]);
            question.setContent(aiQuestion.getContent());
            question.setCreatedBy(currentUser);

            // Set type-specific fields
            switch (aiQuestion.getType()) {
                case MULTIPLE_CHOICE:
                    question.setOptions(aiQuestion.getOptions());
                    question.setCorrectAnswer(aiQuestion.getCorrectAnswer());
                    break;
                case CODING:
                    question.setSampleSolution(aiQuestion.getSampleSolution());
                    if (aiQuestion.getTestCases() != null) {
                        List<com.examportal.entity.model.TestCase> testCases = new java.util.ArrayList<>();
                        for (com.examportal.dto.question.AIGeneratedQuestionDTO.TestCaseDTO tc : aiQuestion.getTestCases()) {
                            testCases.add(new com.examportal.entity.model.TestCase(
                                tc.getInput(),
                                tc.getExpectedOutput(),
                                tc.getIsHidden(),
                                tc.getPoints()
                            ));
                        }
                        question.setTestCases(testCases);
                    }
                    break;
                case TEXT:
                    // For text questions, store key points as a note in the content
                    if (aiQuestion.getKeyPoints() != null && !aiQuestion.getKeyPoints().isEmpty()) {
                        String keyPointsNote = "\n\nKey points to cover:\n" + String.join("\n", aiQuestion.getKeyPoints());
                        question.setContent(question.getContent() + keyPointsNote);
                    }
                    break;
            }

            Question savedQuestion = questionRepository.save(question);
            savedQuestions.add(convertToResponseDTO(savedQuestion));
            log.info("Saved AI-generated question: {}", savedQuestion.getId());
        }

        return savedQuestions;
    }
}
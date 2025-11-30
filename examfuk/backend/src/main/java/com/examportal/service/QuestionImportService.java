package com.examportal.service;

import com.examportal.dto.question.BulkQuestionImportDTO;
import com.examportal.entity.Exam;
import com.examportal.entity.ExamQuestion;
import com.examportal.entity.Question;
import com.examportal.entity.User;
import com.examportal.entity.enums.Difficulty;
import com.examportal.entity.enums.QuestionType;
import com.examportal.repository.ExamQuestionRepository;
import com.examportal.repository.ExamRepository;
import com.examportal.repository.QuestionRepository;
import com.examportal.security.AuthorizationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class QuestionImportService {

    private final QuestionRepository questionRepository;
    private final ExamRepository examRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final AuthorizationService authorizationService;
    private final ObjectMapper objectMapper;

    public int importQuestionsFromFile(UUID examId, MultipartFile file) {
        try {
            String filename = file.getOriginalFilename();
            if (filename == null) {
                throw new RuntimeException("File name is required");
            }

            Exam exam = examRepository.findById(examId)
                    .orElseThrow(() -> new RuntimeException("Exam not found"));

            List<BulkQuestionImportDTO.QuestionImportItem> questions;

            if (filename.endsWith(".json")) {
                questions = importFromJson(file);
            } else if (filename.endsWith(".csv")) {
                questions = importFromCsv(file);
            } else if (filename.endsWith(".txt")) {
                questions = importFromText(file);
            } else {
                throw new RuntimeException("Unsupported file format. Please use JSON, CSV, or TXT");
            }

            return processQuestions(exam, questions);

        } catch (Exception e) {
            log.error("Failed to import questions", e);
            throw new RuntimeException("Failed to import questions: " + e.getMessage());
        }
    }

    private List<BulkQuestionImportDTO.QuestionImportItem> importFromJson(MultipartFile file) throws Exception {
        BulkQuestionImportDTO dto = objectMapper.readValue(file.getInputStream(), BulkQuestionImportDTO.class);
        return dto.getQuestions();
    }

    private List<BulkQuestionImportDTO.QuestionImportItem> importFromCsv(MultipartFile file) throws Exception {
        List<BulkQuestionImportDTO.QuestionImportItem> questions = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            boolean isFirstLine = true;
            
            while ((line = reader.readLine()) != null) {
                // Skip header
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                
                String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1); // Split by comma, ignoring commas in quotes
                
                if (parts.length < 5) {
                    log.warn("Skipping invalid line: {}", line);
                    continue;
                }
                
                BulkQuestionImportDTO.QuestionImportItem item = new BulkQuestionImportDTO.QuestionImportItem();
                item.setType(parts[0].trim().replace("\"", ""));
                item.setTopic(parts[1].trim().replace("\"", ""));
                item.setDifficulty(parts[2].trim().replace("\"", ""));
                item.setContent(parts[3].trim().replace("\"", ""));
                
                // Parse options if multiple choice
                if ("MULTIPLE_CHOICE".equalsIgnoreCase(item.getType()) && parts.length > 4) {
                    String optionsStr = parts[4].trim().replace("\"", "");
                    if (!optionsStr.isEmpty()) {
                        item.setOptions(List.of(optionsStr.split("\\|")));
                    }
                }
                
                // Parse correct answer
                if (parts.length > 5) {
                    item.setCorrectAnswer(parts[5].trim().replace("\"", ""));
                }
                
                // Parse points
                if (parts.length > 6) {
                    try {
                        item.setPoints(Integer.parseInt(parts[6].trim().replace("\"", "")));
                    } catch (NumberFormatException e) {
                        item.setPoints(10); // Default points
                    }
                }
                
                // Parse order
                if (parts.length > 7) {
                    try {
                        item.setOrderNum(Integer.parseInt(parts[7].trim().replace("\"", "")));
                    } catch (NumberFormatException e) {
                        item.setOrderNum(questions.size() + 1);
                    }
                } else {
                    item.setOrderNum(questions.size() + 1);
                }
                
                questions.add(item);
            }
        }
        
        return questions;
    }

    private List<BulkQuestionImportDTO.QuestionImportItem> importFromText(MultipartFile file) throws Exception {
        List<BulkQuestionImportDTO.QuestionImportItem> questions = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            BulkQuestionImportDTO.QuestionImportItem currentQuestion = null;
            List<String> currentOptions = new ArrayList<>();
            int questionNumber = 0;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                
                // Skip empty lines
                if (line.isEmpty()) {
                    continue;
                }
                
                // New question starts with "Q:" or "Question:"
                if (line.startsWith("Q:") || line.startsWith("Question:")) {
                    // Save previous question if exists
                    if (currentQuestion != null) {
                        if (!currentOptions.isEmpty()) {
                            currentQuestion.setOptions(new ArrayList<>(currentOptions));
                        }
                        questions.add(currentQuestion);
                    }
                    
                    // Start new question
                    questionNumber++;
                    currentQuestion = new BulkQuestionImportDTO.QuestionImportItem();
                    currentQuestion.setOrderNum(questionNumber);
                    currentQuestion.setPoints(10); // Default points
                    currentOptions.clear();
                    
                    // Extract question content
                    String content = line.replaceFirst("^(Q:|Question:)\\s*", "");
                    currentQuestion.setContent(content);
                    currentQuestion.setType("MULTIPLE_CHOICE"); // Default type
                    currentQuestion.setTopic("General"); // Default topic
                    currentQuestion.setDifficulty("MEDIUM"); // Default difficulty
                }
                // Type specification
                else if (line.startsWith("Type:")) {
                    if (currentQuestion != null) {
                        String type = line.substring(5).trim().toUpperCase();
                        currentQuestion.setType(type);
                    }
                }
                // Topic specification
                else if (line.startsWith("Topic:")) {
                    if (currentQuestion != null) {
                        currentQuestion.setTopic(line.substring(6).trim());
                    }
                }
                // Difficulty specification
                else if (line.startsWith("Difficulty:")) {
                    if (currentQuestion != null) {
                        String difficulty = line.substring(11).trim().toUpperCase();
                        currentQuestion.setDifficulty(difficulty);
                    }
                }
                // Points specification
                else if (line.startsWith("Points:")) {
                    if (currentQuestion != null) {
                        try {
                            int points = Integer.parseInt(line.substring(7).trim());
                            currentQuestion.setPoints(points);
                        } catch (NumberFormatException e) {
                            log.warn("Invalid points value: {}", line);
                        }
                    }
                }
                // Options (A), B), C), D) or 1), 2), 3), 4)
                else if (line.matches("^[A-Da-d1-4]\\).*")) {
                    if (currentQuestion != null) {
                        String option = line.substring(2).trim();
                        currentOptions.add(option);
                    }
                }
                // Answer specification
                else if (line.startsWith("Answer:") || line.startsWith("Correct:")) {
                    if (currentQuestion != null) {
                        String answer = line.replaceFirst("^(Answer:|Correct:)\\s*", "").trim();
                        currentQuestion.setCorrectAnswer(answer);
                    }
                }
            }
            
            // Don't forget the last question
            if (currentQuestion != null) {
                if (!currentOptions.isEmpty()) {
                    currentQuestion.setOptions(new ArrayList<>(currentOptions));
                }
                questions.add(currentQuestion);
            }
        }
        
        return questions;
    }

    private int processQuestions(Exam exam, List<BulkQuestionImportDTO.QuestionImportItem> items) {
        User currentUser = authorizationService.getCurrentUser();
        int count = 0;
        
        for (BulkQuestionImportDTO.QuestionImportItem item : items) {
            try {
                // Create question
                Question question = new Question();
                question.setType(QuestionType.valueOf(item.getType().toUpperCase()));
                question.setTopic(item.getTopic());
                question.setDifficulty(Difficulty.valueOf(item.getDifficulty().toUpperCase()));
                question.setContent(item.getContent());
                question.setOptions(item.getOptions());
                question.setCorrectAnswer(item.getCorrectAnswer());
                question.setCreatedBy(currentUser);
                
                question = questionRepository.save(question);
                
                // Add to exam
                ExamQuestion examQuestion = new ExamQuestion();
                examQuestion.setExam(exam);
                examQuestion.setQuestion(question);
                examQuestion.setPoints(item.getPoints() != null ? item.getPoints() : 10);
                examQuestion.setOrderNum(item.getOrderNum() != null ? item.getOrderNum() : count + 1);
                
                examQuestionRepository.save(examQuestion);
                count++;
                
            } catch (Exception e) {
                log.error("Failed to import question: {}", item.getContent(), e);
            }
        }
        
        log.info("Imported {} questions to exam {}", count, exam.getId());
        return count;
    }
}

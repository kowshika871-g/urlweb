package com.examportal.dto.question;

import com.examportal.entity.enums.Difficulty;
import com.examportal.entity.enums.QuestionType;
import com.examportal.entity.model.TestCase;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class QuestionResponseDTO {

    private UUID id;
    private QuestionType type;
    private String topic;
    private Difficulty difficulty;
    private List<String> tags;
    private String content;
    
    // For multiple-choice questions
    private List<String> options;
    private String correctAnswer;
    
    // For coding questions
    private List<TestCase> testCases;
    private String sampleSolution;
    
    // Metadata
    private CreatedByInfo createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @Builder
    public static class CreatedByInfo {
        private UUID id;
        private String firstName;
        private String lastName;
        private String email;
    }
}
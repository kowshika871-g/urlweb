package com.examportal.dto.exam;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class ExamResponseDTO {

    private UUID id;
    private String title;
    private String description;
    private Integer duration;
    private Integer passingScore;
    private Boolean isActive;
    private Integer totalPoints;
    private Integer questionCount;
    private List<ExamQuestionInfo> questions;
    private CreatedByInfo createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @Builder
    public static class ExamQuestionInfo {
        private UUID id;
        private UUID questionId;
        private String questionContent;
        private String questionType;
        private String topic;
        private String difficulty;
        private Integer orderNum;
        private Integer points;
        private List<String> options; // For multiple choice questions
        private String content; // Alias for questionContent
    }

    @Data
    @Builder
    public static class CreatedByInfo {
        private UUID id;
        private String firstName;
        private String lastName;
        private String email;
    }
}
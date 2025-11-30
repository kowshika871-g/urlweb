package com.examportal.dto.question;

import lombok.Data;

import java.util.List;

@Data
public class BulkQuestionImportDTO {
    private List<QuestionImportItem> questions;
    
    @Data
    public static class QuestionImportItem {
        private String type; // MULTIPLE_CHOICE or TEXT
        private String topic;
        private String difficulty; // EASY, MEDIUM, HARD
        private String content;
        private List<String> options; // For multiple choice
        private String correctAnswer; // For multiple choice
        private Integer points; // Points for this question in the exam
        private Integer orderNum; // Order in the exam
    }
}

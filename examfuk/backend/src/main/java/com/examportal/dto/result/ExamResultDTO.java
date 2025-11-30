package com.examportal.dto.result;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class ExamResultDTO {
    private UUID id;
    private UUID sessionId;
    private UUID examId;
    private String examTitle;
    private UUID candidateId;
    private String candidateName;
    private String candidateEmail;
    private BigDecimal totalScore;
    private BigDecimal percentage;
    private Boolean passed;
    private String grade;
    private Integer timeTaken;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private List<QuestionResultDTO> questionResults;
    private LocalDateTime gradedAt;
    
    @Data
    @Builder
    public static class QuestionResultDTO {
        private UUID questionId;
        private String questionContent;
        private String questionType;
        private String answer;
        private String correctAnswer;
        private Boolean isCorrect;
        private Integer pointsEarned;
        private Integer pointsPossible;
    }
}

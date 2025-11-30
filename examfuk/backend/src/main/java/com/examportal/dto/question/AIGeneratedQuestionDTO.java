package com.examportal.dto.question;

import com.examportal.entity.enums.Difficulty;
import com.examportal.entity.enums.QuestionType;
import lombok.Data;

import java.util.List;

@Data
public class AIGeneratedQuestionDTO {

    private String content;
    private QuestionType type;
    private String topic;
    private Difficulty difficulty;
    private List<String> options;
    private String correctAnswer;
    private String sampleSolution;
    private List<TestCaseDTO> testCases;
    private List<String> keyPoints;
    private String[] tags;

    @Data
    public static class TestCaseDTO {
        private String input;
        private String expectedOutput;
        private Boolean isHidden;
        private Integer points;
    }
}

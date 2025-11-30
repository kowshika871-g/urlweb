package com.examportal.entity.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuestionResult {
    private UUID questionId;
    private String answer;
    private String code;
    private Boolean isCorrect;
    private Integer pointsEarned;
    private Integer pointsPossible;
    private List<TestResult> testResults;
}
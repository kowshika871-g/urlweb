package com.examportal.dto.question;

import com.examportal.entity.enums.Difficulty;
import com.examportal.entity.enums.QuestionType;
import com.examportal.entity.model.TestCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class UpdateQuestionDTO {

    private QuestionType type;

    @Size(max = 100, message = "Topic must not exceed 100 characters")
    private String topic;

    private Difficulty difficulty;

    @Size(max = 10, message = "Maximum 10 tags allowed")
    private List<@Size(max = 50) String> tags;

    @Size(max = 5000, message = "Content must not exceed 5000 characters")
    private String content;

    // For multiple-choice questions
    @Size(min = 2, max = 6, message = "Multiple choice questions must have 2-6 options")
    private List<@Size(max = 500) String> options;

    @Size(max = 500, message = "Correct answer must not exceed 500 characters")
    private String correctAnswer;

    // For coding questions
    @Valid
    @Size(max = 20, message = "Maximum 20 test cases allowed")
    private List<TestCase> testCases;

    @Size(max = 10000, message = "Sample solution must not exceed 10000 characters")
    private String sampleSolution;

    public void validate() {
        if (type == QuestionType.MULTIPLE_CHOICE) {
            if (options != null && correctAnswer != null && !options.contains(correctAnswer)) {
                throw new IllegalArgumentException("Correct answer must be one of the provided options");
            }
        }
    }
}
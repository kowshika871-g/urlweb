package com.examportal.dto.question;

import com.examportal.entity.enums.Difficulty;
import com.examportal.entity.enums.QuestionType;
import com.examportal.entity.model.TestCase;
import com.examportal.validation.ValidQuestion;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@ValidQuestion
public class CreateQuestionDTO {

    @NotNull(message = "Question type is required")
    private QuestionType type;

    @NotBlank(message = "Topic is required")
    @Size(max = 100, message = "Topic must not exceed 100 characters")
    private String topic;

    @NotNull(message = "Difficulty is required")
    private Difficulty difficulty;

    @Size(max = 10, message = "Maximum 10 tags allowed")
    private List<@NotBlank @Size(max = 50) String> tags;

    @NotBlank(message = "Question content is required")
    @Size(max = 5000, message = "Content must not exceed 5000 characters")
    private String content;

    // For multiple-choice questions
    @Size(min = 2, max = 6, message = "Multiple choice questions must have 2-6 options")
    private List<@NotBlank @Size(max = 500) String> options;

    @Size(max = 500, message = "Correct answer must not exceed 500 characters")
    private String correctAnswer;

    // For coding questions
    @Valid
    @Size(max = 20, message = "Maximum 20 test cases allowed")
    private List<TestCase> testCases;

    @Size(max = 10000, message = "Sample solution must not exceed 10000 characters")
    private String sampleSolution;

    public void validate() {
        switch (type) {
            case MULTIPLE_CHOICE:
                if (options == null || options.size() < 2) {
                    throw new IllegalArgumentException("Multiple choice questions must have at least 2 options");
                }
                if (correctAnswer == null || correctAnswer.trim().isEmpty()) {
                    throw new IllegalArgumentException("Multiple choice questions must have a correct answer");
                }
                if (!options.contains(correctAnswer)) {
                    throw new IllegalArgumentException("Correct answer must be one of the provided options");
                }
                break;
            case CODING:
                if (testCases == null || testCases.isEmpty()) {
                    throw new IllegalArgumentException("Coding questions must have at least one test case");
                }
                break;
            case TEXT:
                // Text questions don't require additional validation
                break;
        }
    }
}
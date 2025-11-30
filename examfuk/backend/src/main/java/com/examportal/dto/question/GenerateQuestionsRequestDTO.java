package com.examportal.dto.question;

import com.examportal.entity.enums.Difficulty;
import com.examportal.entity.enums.QuestionType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class GenerateQuestionsRequestDTO {

    @NotBlank(message = "Topic is required")
    private String topic;

    @NotEmpty(message = "At least one question type is required")
    private List<QuestionType> questionTypes;

    @Min(value = 1, message = "Count must be at least 1")
    @Max(value = 10, message = "Count cannot exceed 10")
    private Integer count = 5;

    private Difficulty difficulty = Difficulty.MEDIUM;

    private String additionalContext;
}

package com.examportal.dto.exam;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class CreateExamDTO {

    @NotBlank(message = "Exam title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @NotNull(message = "Duration is required")
    @Min(value = 15, message = "Duration must be at least 15 minutes")
    @Max(value = 180, message = "Duration must not exceed 180 minutes")
    private Integer duration;

    @NotNull(message = "Passing score is required")
    @Min(value = 0, message = "Passing score must be at least 0")
    @Max(value = 100, message = "Passing score must not exceed 100")
    private Integer passingScore;

    private Boolean isActive = true;

    private List<ExamQuestionDTO> questions;

    @Data
    public static class ExamQuestionDTO {
        private UUID questionId;
        private Integer orderNum;
        private Integer points;
    }
}
package com.examportal.dto.exam;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ExamSummaryDTO {

    private UUID id;
    private String title;
    private String description;
    private Integer duration;
    private Integer passingScore;
    private Boolean isActive;
    private Integer questionCount;
    private Integer totalPoints;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
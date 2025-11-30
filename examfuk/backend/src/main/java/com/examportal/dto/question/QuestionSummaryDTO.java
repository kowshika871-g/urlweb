package com.examportal.dto.question;

import com.examportal.entity.enums.Difficulty;
import com.examportal.entity.enums.QuestionType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class QuestionSummaryDTO {

    private UUID id;
    private QuestionType type;
    private String topic;
    private Difficulty difficulty;
    private List<String> tags;
    private String contentPreview; // First 200 characters of content
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
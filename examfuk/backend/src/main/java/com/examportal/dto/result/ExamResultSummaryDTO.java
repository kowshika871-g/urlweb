package com.examportal.dto.result;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ExamResultSummaryDTO {
    private UUID id;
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
    private LocalDateTime gradedAt;
}

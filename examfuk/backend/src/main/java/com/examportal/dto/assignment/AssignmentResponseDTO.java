package com.examportal.dto.assignment;

import com.examportal.entity.enums.AssignmentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class AssignmentResponseDTO {

    private UUID id;
    private ExamInfo exam;
    private CandidateInfo candidate;
    private RecruiterInfo assignedBy;
    private String accessToken;
    private LocalDateTime deadline;
    private AssignmentStatus status;
    private Boolean isExpired;
    private Boolean isActive;
    private LocalDateTime createdAt;

    @Data
    @Builder
    public static class ExamInfo {
        private UUID id;
        private String title;
        private String description;
        private Integer duration;
        private Integer passingScore;
        private Integer questionCount;
    }

    @Data
    @Builder
    public static class CandidateInfo {
        private UUID id;
        private String firstName;
        private String lastName;
        private String email;
    }

    @Data
    @Builder
    public static class RecruiterInfo {
        private UUID id;
        private String firstName;
        private String lastName;
        private String email;
    }
}

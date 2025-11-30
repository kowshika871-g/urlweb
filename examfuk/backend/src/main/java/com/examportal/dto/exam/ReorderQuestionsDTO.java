package com.examportal.dto.exam;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class ReorderQuestionsDTO {

    @NotEmpty(message = "Question order list cannot be empty")
    private List<QuestionOrder> questionOrders;

    @Data
    public static class QuestionOrder {
        private UUID examQuestionId;
        private Integer orderNum;
    }
}

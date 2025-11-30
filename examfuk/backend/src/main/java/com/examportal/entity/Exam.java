package com.examportal.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "exams")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Exam extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Integer duration; // in minutes

    @Column(name = "passing_score", nullable = false)
    private Integer passingScore; // percentage

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @OneToMany(mappedBy = "exam", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ExamQuestion> examQuestions = new ArrayList<>();

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    public void addQuestion(Question question, Integer orderNum, Integer points) {
        ExamQuestion examQuestion = new ExamQuestion();
        examQuestion.setExam(this);
        examQuestion.setQuestion(question);
        examQuestion.setOrderNum(orderNum);
        examQuestion.setPoints(points);
        examQuestions.add(examQuestion);
    }

    public void removeQuestion(Question question) {
        examQuestions.removeIf(eq -> eq.getQuestion().equals(question));
    }

    public Integer getTotalPoints() {
        return examQuestions.stream()
                .mapToInt(ExamQuestion::getPoints)
                .sum();
    }
}
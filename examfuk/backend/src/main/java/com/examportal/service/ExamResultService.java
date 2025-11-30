package com.examportal.service;

import com.examportal.dto.result.ExamResultDTO;
import com.examportal.dto.result.ExamResultSummaryDTO;
import com.examportal.entity.*;
import com.examportal.entity.enums.QuestionType;
import com.examportal.entity.model.QuestionResult;
import com.examportal.repository.*;
import com.examportal.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ExamResultService {

    private final ExamResultRepository examResultRepository;
    private final ExamSessionRepository examSessionRepository;
    private final AnswerRepository answerRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final QuestionRepository questionRepository;
    private final AuthorizationService authorizationService;

    public ExamResultDTO gradeExam(UUID sessionId) {
        ExamSession session = examSessionRepository.findByIdWithAnswers(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        if (examResultRepository.existsBySession(session)) {
            throw new RuntimeException("Exam already graded");
        }

        List<Answer> answers = answerRepository.findBySession(session);
        List<ExamQuestion> examQuestions = examQuestionRepository.findByExamOrderByOrderNum(session.getExam());

        List<QuestionResult> questionResults = new ArrayList<>();
        int totalPoints = 0;
        int earnedPoints = 0;

        for (ExamQuestion examQuestion : examQuestions) {
            Question question = examQuestion.getQuestion();
            Answer answer = answers.stream()
                    .filter(a -> a.getQuestion().getId().equals(question.getId()))
                    .findFirst()
                    .orElse(null);

            QuestionResult result = gradeQuestion(question, answer, examQuestion.getPoints());
            questionResults.add(result);

            totalPoints += examQuestion.getPoints();
            earnedPoints += result.getPointsEarned();
        }

        BigDecimal percentage = totalPoints > 0
                ? BigDecimal.valueOf(earnedPoints)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalPoints), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        boolean passed = percentage.compareTo(BigDecimal.valueOf(session.getExam().getPassingScore())) >= 0;

        int timeTaken = (int) Duration.between(session.getStartTime(), LocalDateTime.now()).toMinutes();

        ExamResult examResult = new ExamResult();
        examResult.setSession(session);
        examResult.setExam(session.getExam());
        examResult.setCandidate(session.getCandidate());
        examResult.setTotalScore(BigDecimal.valueOf(earnedPoints));
        examResult.setPercentage(percentage);
        examResult.setPassed(passed);
        examResult.setQuestionResults(questionResults);
        examResult.setTimeTaken(timeTaken);
        examResult.setFlaggedForReview(false);

        examResult = examResultRepository.save(examResult);
        log.info("Graded exam for session {} - Score: {}/{} ({}%)", sessionId, earnedPoints, totalPoints, percentage);

        return mapToDTO(examResult);
    }

    private QuestionResult gradeQuestion(Question question, Answer answer, int pointsPossible) {
        QuestionResult result = new QuestionResult();
        result.setQuestionId(question.getId());
        result.setPointsPossible(pointsPossible);

        if (answer == null || answer.getAnswer() == null || answer.getAnswer().trim().isEmpty()) {
            result.setAnswer(null);
            result.setIsCorrect(false);
            result.setPointsEarned(0);
            return result;
        }

        result.setAnswer(answer.getAnswer());

        if (question.getType() == QuestionType.MULTIPLE_CHOICE) {
            boolean isCorrect = answer.getAnswer().trim().equalsIgnoreCase(question.getCorrectAnswer().trim());
            result.setIsCorrect(isCorrect);
            result.setPointsEarned(isCorrect ? pointsPossible : 0);
        } else {
            // For TEXT questions, mark as needs manual review
            result.setIsCorrect(null);
            result.setPointsEarned(0);
        }

        return result;
    }

    @Transactional(readOnly = true)
    public ExamResultDTO getResultById(UUID resultId) {
        ExamResult result = examResultRepository.findById(resultId)
                .orElseThrow(() -> new RuntimeException("Result not found"));
        return mapToDTO(result);
    }

    @Transactional(readOnly = true)
    public Page<ExamResultSummaryDTO> getAllResults(Pageable pageable) {
        return examResultRepository.findAll(pageable)
                .map(this::mapToSummaryDTO);
    }

    @Transactional(readOnly = true)
    public Page<ExamResultSummaryDTO> getResultsByExam(UUID examId, Pageable pageable) {
        Exam exam = new Exam();
        exam.setId(examId);
        return examResultRepository.findByExam(exam, pageable)
                .map(this::mapToSummaryDTO);
    }

    @Transactional(readOnly = true)
    public Page<ExamResultSummaryDTO> getMyResults(Pageable pageable) {
        User currentUser = authorizationService.getCurrentUser();
        return examResultRepository.findByCandidate(currentUser, pageable)
                .map(this::mapToSummaryDTO);
    }

    private ExamResultDTO mapToDTO(ExamResult result) {
        List<ExamResultDTO.QuestionResultDTO> questionResultDTOs = result.getQuestionResults().stream()
                .map(qr -> {
                    Question question = questionRepository.findById(qr.getQuestionId()).orElse(null);
                    return ExamResultDTO.QuestionResultDTO.builder()
                            .questionId(qr.getQuestionId())
                            .questionContent(question != null ? question.getContent() : "")
                            .questionType(question != null ? question.getType().name() : "")
                            .answer(qr.getAnswer())
                            .correctAnswer(question != null ? question.getCorrectAnswer() : null)
                            .isCorrect(qr.getIsCorrect())
                            .pointsEarned(qr.getPointsEarned())
                            .pointsPossible(qr.getPointsPossible())
                            .build();
                })
                .collect(Collectors.toList());

        long correctAnswers = result.getQuestionResults().stream()
                .filter(qr -> qr.getIsCorrect() != null && qr.getIsCorrect())
                .count();

        return ExamResultDTO.builder()
                .id(result.getId())
                .sessionId(result.getSession().getId())
                .examId(result.getExam().getId())
                .examTitle(result.getExam().getTitle())
                .candidateId(result.getCandidate().getId())
                .candidateName(result.getCandidate().getFirstName() + " " + result.getCandidate().getLastName())
                .candidateEmail(result.getCandidate().getEmail())
                .totalScore(result.getTotalScore())
                .percentage(result.getPercentage())
                .passed(result.getPassed())
                .grade(result.getGrade())
                .timeTaken(result.getTimeTaken())
                .totalQuestions(result.getQuestionResults().size())
                .correctAnswers((int) correctAnswers)
                .questionResults(questionResultDTOs)
                .gradedAt(result.getGradedAt())
                .build();
    }

    private ExamResultSummaryDTO mapToSummaryDTO(ExamResult result) {
        return ExamResultSummaryDTO.builder()
                .id(result.getId())
                .examId(result.getExam().getId())
                .examTitle(result.getExam().getTitle())
                .candidateId(result.getCandidate().getId())
                .candidateName(result.getCandidate().getFirstName() + " " + result.getCandidate().getLastName())
                .candidateEmail(result.getCandidate().getEmail())
                .totalScore(result.getTotalScore())
                .percentage(result.getPercentage())
                .passed(result.getPassed())
                .grade(result.getGrade())
                .timeTaken(result.getTimeTaken())
                .gradedAt(result.getGradedAt())
                .build();
    }
}

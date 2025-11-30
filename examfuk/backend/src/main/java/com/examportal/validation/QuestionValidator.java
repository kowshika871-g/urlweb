package com.examportal.validation;

import com.examportal.dto.question.CreateQuestionDTO;
import com.examportal.entity.enums.QuestionType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class QuestionValidator implements ConstraintValidator<ValidQuestion, CreateQuestionDTO> {

    @Override
    public void initialize(ValidQuestion constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(CreateQuestionDTO question, ConstraintValidatorContext context) {
        if (question == null || question.getType() == null) {
            return false;
        }

        context.disableDefaultConstraintViolation();

        switch (question.getType()) {
            case MULTIPLE_CHOICE:
                return validateMultipleChoice(question, context);
            case CODING:
                return validateCoding(question, context);
            case TEXT:
                return validateText(question, context);
            default:
                context.buildConstraintViolationWithTemplate("Invalid question type")
                        .addPropertyNode("type")
                        .addConstraintViolation();
                return false;
        }
    }

    private boolean validateMultipleChoice(CreateQuestionDTO question, ConstraintValidatorContext context) {
        boolean isValid = true;

        if (question.getOptions() == null || question.getOptions().size() < 2) {
            context.buildConstraintViolationWithTemplate("Multiple choice questions must have at least 2 options")
                    .addPropertyNode("options")
                    .addConstraintViolation();
            isValid = false;
        }

        if (question.getCorrectAnswer() == null || question.getCorrectAnswer().trim().isEmpty()) {
            context.buildConstraintViolationWithTemplate("Multiple choice questions must have a correct answer")
                    .addPropertyNode("correctAnswer")
                    .addConstraintViolation();
            isValid = false;
        }

        if (question.getOptions() != null && question.getCorrectAnswer() != null 
            && !question.getOptions().contains(question.getCorrectAnswer())) {
            context.buildConstraintViolationWithTemplate("Correct answer must be one of the provided options")
                    .addPropertyNode("correctAnswer")
                    .addConstraintViolation();
            isValid = false;
        }

        // Clear coding-specific fields
        if (question.getTestCases() != null && !question.getTestCases().isEmpty()) {
            context.buildConstraintViolationWithTemplate("Multiple choice questions should not have test cases")
                    .addPropertyNode("testCases")
                    .addConstraintViolation();
            isValid = false;
        }

        return isValid;
    }

    private boolean validateCoding(CreateQuestionDTO question, ConstraintValidatorContext context) {
        boolean isValid = true;

        if (question.getTestCases() == null || question.getTestCases().isEmpty()) {
            context.buildConstraintViolationWithTemplate("Coding questions must have at least one test case")
                    .addPropertyNode("testCases")
                    .addConstraintViolation();
            isValid = false;
        }

        // Validate test cases
        if (question.getTestCases() != null) {
            for (int i = 0; i < question.getTestCases().size(); i++) {
                var testCase = question.getTestCases().get(i);
                if (testCase.getInput() == null || testCase.getExpectedOutput() == null) {
                    context.buildConstraintViolationWithTemplate("Test case input and expected output are required")
                            .addPropertyNode("testCases[" + i + "]")
                            .addConstraintViolation();
                    isValid = false;
                }
            }
        }

        // Clear multiple-choice specific fields
        if (question.getOptions() != null && !question.getOptions().isEmpty()) {
            context.buildConstraintViolationWithTemplate("Coding questions should not have options")
                    .addPropertyNode("options")
                    .addConstraintViolation();
            isValid = false;
        }

        if (question.getCorrectAnswer() != null && !question.getCorrectAnswer().trim().isEmpty()) {
            context.buildConstraintViolationWithTemplate("Coding questions should not have a correct answer field")
                    .addPropertyNode("correctAnswer")
                    .addConstraintViolation();
            isValid = false;
        }

        return isValid;
    }

    private boolean validateText(CreateQuestionDTO question, ConstraintValidatorContext context) {
        boolean isValid = true;

        // Clear type-specific fields
        if (question.getOptions() != null && !question.getOptions().isEmpty()) {
            context.buildConstraintViolationWithTemplate("Text questions should not have options")
                    .addPropertyNode("options")
                    .addConstraintViolation();
            isValid = false;
        }

        if (question.getCorrectAnswer() != null && !question.getCorrectAnswer().trim().isEmpty()) {
            context.buildConstraintViolationWithTemplate("Text questions should not have a correct answer field")
                    .addPropertyNode("correctAnswer")
                    .addConstraintViolation();
            isValid = false;
        }

        if (question.getTestCases() != null && !question.getTestCases().isEmpty()) {
            context.buildConstraintViolationWithTemplate("Text questions should not have test cases")
                    .addPropertyNode("testCases")
                    .addConstraintViolation();
            isValid = false;
        }

        return isValid;
    }
}
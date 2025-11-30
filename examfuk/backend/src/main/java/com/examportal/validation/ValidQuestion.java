package com.examportal.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = QuestionValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidQuestion {
    String message() default "Invalid question data";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
package com.examportal.entity.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestResult {
    private TestCase testCase;
    private Boolean passed;
    private String actualOutput;
    private String error;
}
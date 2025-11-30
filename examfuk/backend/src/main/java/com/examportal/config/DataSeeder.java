package com.examportal.config;

import com.examportal.entity.*;
import com.examportal.entity.enums.*;
import com.examportal.entity.model.TestCase;
import com.examportal.repository.*;
import com.examportal.service.PermissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@Profile({"dev", "prod"})
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final ExamRepository examRepository;
    private final PasswordEncoder passwordEncoder;
    private final PermissionService permissionService;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            log.info("Seeding development data...");
            seedUsers();
            seedQuestions();
            seedExams();
            log.info("Development data seeding completed.");
        }
    }

    private void seedUsers() {
        // Create admin user
        User admin = new User();
        admin.setEmail("admin@examportal.com");
        admin.setPasswordHash(passwordEncoder.encode("admin123"));
        admin.setFirstName("Admin");
        admin.setLastName("User");
        admin.setRole(UserRole.ADMIN);
        admin.setIsActive(true);
        admin = userRepository.save(admin);
        permissionService.createDefaultPermissions(admin.getId());

        // Create recruiter user
        User recruiter = new User();
        recruiter.setEmail("recruiter@examportal.com");
        recruiter.setPasswordHash(passwordEncoder.encode("recruiter123"));
        recruiter.setFirstName("John");
        recruiter.setLastName("Recruiter");
        recruiter.setRole(UserRole.RECRUITER);
        recruiter.setIsActive(true);
        recruiter = userRepository.save(recruiter);
        permissionService.createDefaultPermissions(recruiter.getId());

        // Create candidate user
        User candidate = new User();
        candidate.setEmail("candidate@examportal.com");
        candidate.setPasswordHash(passwordEncoder.encode("candidate123"));
        candidate.setFirstName("Jane");
        candidate.setLastName("Candidate");
        candidate.setRole(UserRole.CANDIDATE);
        candidate.setIsActive(true);
        candidate = userRepository.save(candidate);
        permissionService.createDefaultPermissions(candidate.getId());

        log.info("Created {} users", userRepository.count());
    }

    private void seedQuestions() {
        User recruiter = userRepository.findByEmail("recruiter@examportal.com").orElse(null);
        if (recruiter == null) return;

        // Multiple choice question
        Question mcQuestion = new Question();
        mcQuestion.setType(QuestionType.MULTIPLE_CHOICE);
        mcQuestion.setTopic("Java Basics");
        mcQuestion.setDifficulty(Difficulty.EASY);
        mcQuestion.setTags(new String[]{"java", "oop", "basics"});
        mcQuestion.setContent("What is the correct way to declare a variable in Java?");
        mcQuestion.setOptions(Arrays.asList(
                "var x = 10;",
                "int x = 10;",
                "x = 10;",
                "declare int x = 10;"
        ));
        mcQuestion.setCorrectAnswer("int x = 10;");
        mcQuestion.setCreatedBy(recruiter);
        questionRepository.save(mcQuestion);

        // Coding question
        Question codingQuestion = new Question();
        codingQuestion.setType(QuestionType.CODING);
        codingQuestion.setTopic("Algorithms");
        codingQuestion.setDifficulty(Difficulty.MEDIUM);
        codingQuestion.setTags(new String[]{"algorithms", "arrays", "sorting"});
        codingQuestion.setContent("Write a function to find the maximum element in an array.");
        codingQuestion.setTestCases(Arrays.asList(
                new TestCase("[1, 2, 3, 4, 5]", "5", false, 10),
                new TestCase("[10, 5, 8, 3]", "10", false, 10),
                new TestCase("[-1, -5, -2]", "-1", true, 5)
        ));
        codingQuestion.setSampleSolution("""
                public int findMax(int[] arr) {
                    if (arr.length == 0) return 0;
                    int max = arr[0];
                    for (int i = 1; i < arr.length; i++) {
                        if (arr[i] > max) {
                            max = arr[i];
                        }
                    }
                    return max;
                }
                """);
        codingQuestion.setCreatedBy(recruiter);
        questionRepository.save(codingQuestion);

        // Text question
        Question textQuestion = new Question();
        textQuestion.setType(QuestionType.TEXT);
        textQuestion.setTopic("System Design");
        textQuestion.setDifficulty(Difficulty.HARD);
        textQuestion.setTags(new String[]{"system-design", "architecture", "scalability"});
        textQuestion.setContent("Explain how you would design a scalable chat application that can handle millions of users.");
        textQuestion.setCreatedBy(recruiter);
        questionRepository.save(textQuestion);

        log.info("Created {} questions", questionRepository.count());
    }

    private void seedExams() {
        User recruiter = userRepository.findByEmail("recruiter@examportal.com").orElse(null);
        List<Question> questions = questionRepository.findAll();
        
        if (recruiter == null || questions.isEmpty()) return;

        // Create sample exam
        Exam exam = new Exam();
        exam.setTitle("Java Developer Assessment");
        exam.setDescription("A comprehensive assessment for Java developers covering basics, algorithms, and system design.");
        exam.setDuration(90); // 90 minutes
        exam.setPassingScore(70); // 70%
        exam.setCreatedBy(recruiter);
        exam.setIsActive(true);
        
        examRepository.save(exam);

        // Add questions to exam
        for (int i = 0; i < questions.size(); i++) {
            exam.addQuestion(questions.get(i), i + 1, 25); // 25 points each
        }
        
        examRepository.save(exam);

        log.info("Created {} exams", examRepository.count());
    }
}
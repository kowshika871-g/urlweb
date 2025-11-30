# Requirements Document

## Introduction

The IT Interview Exam Portal is a web-based platform designed to facilitate technical assessments for IT job candidates. The system enables recruiters and hiring managers to create, administer, and evaluate technical exams, while providing candidates with a streamlined interface to complete assessments. The portal supports multiple question types including multiple-choice questions, coding challenges, and technical scenario-based questions, with automated grading capabilities and comprehensive result analytics.

## Glossary

- **Portal**: The IT Interview Exam Portal system
- **Recruiter**: A user with permissions to create, manage, and evaluate exams
- **Candidate**: A user who takes exams assigned to them
- **Exam**: A collection of questions with defined time limits and passing criteria
- **Question Bank**: A repository of reusable questions organized by topic and difficulty
- **Assessment Session**: An active instance of a candidate taking an exam
- **Proctoring**: Monitoring mechanisms to ensure exam integrity
- **Auto-grading**: Automated evaluation of candidate responses
- **Result Dashboard**: Interface displaying exam performance metrics and analytics

## Requirements

### Requirement 1: User Authentication and Authorization

**User Story:** As a recruiter or candidate, I want to securely access the portal with role-based permissions, so that I can perform actions appropriate to my role.

#### Acceptance Criteria

1. WHEN a user submits valid credentials, THE Portal SHALL authenticate the user and grant access to role-specific features
2. THE Portal SHALL support two distinct user roles: Recruiter and Candidate
3. WHEN a user attempts to access a feature without proper authorization, THE Portal SHALL deny access and display an appropriate error message
4. THE Portal SHALL maintain secure session management with automatic timeout after 30 minutes of inactivity
5. WHEN a user logs out, THE Portal SHALL terminate the session and clear all authentication tokens

### Requirement 2: Exam Creation and Management

**User Story:** As a recruiter, I want to create and configure exams with various question types, so that I can assess candidates on relevant technical skills.

#### Acceptance Criteria

1. THE Portal SHALL allow recruiters to create exams with a title, description, duration, and passing score
2. WHEN a recruiter adds questions to an exam, THE Portal SHALL support multiple-choice, coding challenge, and text-based question types
3. THE Portal SHALL enable recruiters to set point values for each question within an exam
4. WHEN a recruiter saves an exam, THE Portal SHALL validate that the exam contains at least one question and has a valid duration between 15 and 180 minutes
5. THE Portal SHALL allow recruiters to edit or delete exams that have not been assigned to candidates

### Requirement 3: Question Bank Management

**User Story:** As a recruiter, I want to maintain a reusable question bank organized by topic and difficulty, so that I can efficiently create exams without recreating questions.

#### Acceptance Criteria

1. THE Portal SHALL provide a question bank interface where recruiters can create, edit, and delete questions
2. WHEN a recruiter creates a question, THE Portal SHALL require categorization by topic and difficulty level
3. THE Portal SHALL support tagging questions with technology keywords for searchability
4. WHEN a recruiter searches the question bank, THE Portal SHALL filter results based on topic, difficulty, and keyword tags
5. THE Portal SHALL allow recruiters to add questions from the question bank to exams through selection

### Requirement 4: Candidate Exam Assignment

**User Story:** As a recruiter, I want to assign exams to specific candidates with unique access links, so that only authorized candidates can take the assessment.

#### Acceptance Criteria

1. WHEN a recruiter assigns an exam to a candidate, THE Portal SHALL generate a unique access link valid for 7 days
2. THE Portal SHALL send an email notification to the candidate containing the exam access link and instructions
3. WHEN a candidate accesses an exam link, THE Portal SHALL verify the link validity and candidate identity before granting access
4. THE Portal SHALL allow recruiters to set a deadline by which the candidate must complete the exam
5. THE Portal SHALL prevent candidates from accessing an exam after the deadline has passed

### Requirement 5: Exam Taking Interface

**User Story:** As a candidate, I want an intuitive interface to take exams with clear instructions and progress tracking, so that I can focus on answering questions effectively.

#### Acceptance Criteria

1. WHEN a candidate starts an exam, THE Portal SHALL display a countdown timer showing remaining time
2. THE Portal SHALL present questions one at a time with navigation controls to move between questions
3. WHEN a candidate submits an answer, THE Portal SHALL save the response immediately to prevent data loss
4. THE Portal SHALL display a progress indicator showing the number of answered and unanswered questions
5. WHEN the exam timer reaches zero, THE Portal SHALL automatically submit the exam and end the assessment session

### Requirement 6: Coding Challenge Execution

**User Story:** As a candidate, I want to write and test code within the portal for coding challenges, so that I can validate my solutions before submission.

#### Acceptance Criteria

1. WHERE an exam includes coding challenges, THE Portal SHALL provide a code editor with syntax highlighting for common programming languages
2. THE Portal SHALL support at least three programming languages: JavaScript, Python, and Java
3. WHEN a candidate requests to run code, THE Portal SHALL execute the code in a secure sandbox environment and return output within 10 seconds
4. THE Portal SHALL display compilation errors or runtime errors to the candidate with descriptive messages
5. WHEN a candidate submits a coding challenge, THE Portal SHALL run the code against predefined test cases and store the results

### Requirement 7: Automated Grading

**User Story:** As a recruiter, I want the system to automatically grade exams where possible, so that I can quickly review candidate performance without manual scoring.

#### Acceptance Criteria

1. WHEN a candidate completes an exam, THE Portal SHALL automatically grade all multiple-choice questions by comparing answers to correct responses
2. WHERE an exam includes coding challenges, THE Portal SHALL evaluate code submissions against test cases and assign scores based on pass rate
3. THE Portal SHALL calculate a total score as a percentage based on points earned versus total possible points
4. THE Portal SHALL determine pass or fail status by comparing the total score to the exam passing threshold
5. WHEN grading is complete, THE Portal SHALL update the exam status to "Graded" and make results available to recruiters

### Requirement 8: Results and Analytics Dashboard

**User Story:** As a recruiter, I want to view detailed exam results and analytics, so that I can make informed hiring decisions based on candidate performance.

#### Acceptance Criteria

1. THE Portal SHALL display a results dashboard showing all completed exams with candidate names, scores, and pass/fail status
2. WHEN a recruiter selects a specific exam result, THE Portal SHALL show a detailed breakdown of answers for each question
3. THE Portal SHALL provide analytics including average score, pass rate, and time taken across all candidates for an exam
4. WHERE coding challenges are included, THE Portal SHALL display the candidate's submitted code and test case results
5. THE Portal SHALL allow recruiters to export exam results to CSV format for external analysis

### Requirement 9: Exam Integrity and Proctoring

**User Story:** As a recruiter, I want basic proctoring features to ensure exam integrity, so that I can trust the validity of assessment results.

#### Acceptance Criteria

1. WHEN a candidate starts an exam, THE Portal SHALL enter full-screen mode and display a warning if the candidate exits full-screen
2. THE Portal SHALL log all tab switches and window focus changes during an assessment session
3. THE Portal SHALL prevent candidates from copying exam questions or answers to the clipboard
4. WHEN suspicious activity is detected, THE Portal SHALL flag the exam result for recruiter review
5. THE Portal SHALL randomize question order for each candidate to reduce answer sharing

### Requirement 10: System Administration

**User Story:** As a recruiter with admin privileges, I want to manage user accounts and system settings, so that I can maintain the portal effectively.

#### Acceptance Criteria

1. THE Portal SHALL allow admin users to create, edit, and deactivate recruiter and candidate accounts
2. WHEN an admin creates a user account, THE Portal SHALL send a welcome email with login credentials
3. THE Portal SHALL provide system configuration options for email templates, session timeout duration, and default exam settings
4. THE Portal SHALL maintain an audit log of all user actions including exam creation, assignment, and result access
5. THE Portal SHALL allow admins to view system usage statistics including active users, total exams, and completion rates

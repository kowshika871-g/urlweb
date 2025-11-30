# Implementation Plan

## Overview
This implementation plan breaks down the IT Interview Exam Portal into incremental coding tasks. Each task builds on previous work, starting with foundational infrastructure and progressing through core features. The plan focuses on implementing a working MVP that can be deployed and tested, with scalability features integrated from the start.

---

- [x] 1. Initialize project structure and development environment



  - Create project structure with separate frontend and backend directories
  - Initialize Spring Boot project with Spring Initializr (Spring Boot 3.x, Java 17+)
  - Add dependencies: Spring Web, Spring Data JPA, Spring Security, Spring Data Redis, PostgreSQL Driver, Lombok, Validation
  - Set up React frontend with TypeScript and Vite
  - Configure application.yml for Spring Boot (database, Redis, server port)
  - Create Docker Compose file for local development (PostgreSQL, Redis)
  - Set up Maven/Gradle build configuration
  - _Requirements: All requirements depend on proper project setup_

- [x] 2. Implement database schema and JPA entities



  - Configure Flyway or Liquibase for database migrations
  - Write migration scripts to create all database tables (users, questions, exams, exam_questions, assignments, exam_sessions, answers, exam_results)
  - Create database indexes for performance optimization
  - Configure HikariCP connection pool in application.yml
  - Create JPA entities for all domain models (User, Question, Exam, Assignment, ExamSession, Answer, ExamResult)
  - Add JPA annotations (@Entity, @Table, @Id, @ManyToOne, @OneToMany, etc.)
  - Create custom JSON converter for JSONB columns
  - Write data seeding script using CommandLineRunner for development
  - _Requirements: 1.1, 1.2, 2.1, 3.1, 4.1, 5.1, 6.1, 7.1, 8.1, 9.1, 10.1_

- [x] 3. Build authentication and authorization system with Spring Security



  - [x] 3.1 Create JPA repositories and user service


    - Create UserRepository interface extending JpaRepository
    - Implement UserService with password encoding using BCryptPasswordEncoder
    - Write user CRUD operations (create, read, update, delete)
    - Create UserDetailsService implementation for Spring Security
    - _Requirements: 1.1, 1.2, 10.1_
  
  - [x] 3.2 Implement JWT authentication with Spring Security


    - Add jjwt dependency for JWT handling
    - Create JwtTokenProvider utility class for token generation and validation
    - Implement JwtAuthenticationFilter to validate tokens on each request
    - Create AuthController with login and logout endpoints
    - Implement refresh token mechanism
    - Configure SecurityFilterChain with JWT filter
    - _Requirements: 1.1, 1.4, 1.5_
  
  - [x] 3.3 Implement role-based authorization


    - Configure method-level security with @PreAuthorize annotations
    - Create custom authorization expressions for recruiter and candidate roles
    - Implement AccessDeniedException handler for unauthorized access
    - Add role checks to controller endpoints
    - _Requirements: 1.2, 1.3_
  
  - [x] 3.4 Integrate Redis for session management


    - Add Spring Data Redis dependency
    - Configure RedisTemplate and RedisConnectionFactory
    - Implement session storage in Redis with 30-minute TTL using @Cacheable
    - Create session validation and cleanup scheduled task
    - _Requirements: 1.4_

- [x] 4. Create question bank management system



  - [x] 4.1 Create question repository and DTOs


    - Create QuestionRepository interface extending JpaRepository
    - Create DTOs: CreateQuestionDTO, UpdateQuestionDTO, QuestionResponseDTO
    - Add Bean Validation annotations (@NotNull, @NotBlank, @Size, etc.)
    - Implement custom validators for question types and test cases
    - _Requirements: 3.1, 3.2_
  
  - [x] 4.2 Build QuestionService and REST controller


    - Create QuestionService with CRUD operations
    - Create QuestionController with REST endpoints
    - Implement POST /api/questions endpoint to create questions
    - Implement GET /api/questions endpoint with pagination (Pageable)
    - Implement GET /api/questions/{id} endpoint to retrieve single question
    - Implement PUT /api/questions/{id} endpoint to update questions
    - Implement DELETE /api/questions/{id} endpoint to delete questions
    - Add @PreAuthorize("hasRole('RECRUITER')") to all endpoints
    - _Requirements: 3.1_
  
  - [x] 4.3 Implement question search with Spring Data JPA




    - Create custom query methods in QuestionRepository using @Query
    - Implement GET /api/questions/search endpoint with @RequestParam
    - Add filtering by topic, difficulty, and tags using Specification API
    - Implement full-text search using PostgreSQL full-text search
    - Add @Cacheable annotation for caching search results in Redis
    - _Requirements: 3.3, 3.4_

- [x] 5. Develop exam creation and management features



  - [x] 5.1 Create exam repositories and DTOs


    - Create ExamRepository and ExamQuestionRepository extending JpaRepository
    - Create DTOs: CreateExamDTO, UpdateExamDTO, ExamResponseDTO, AddQuestionDTO
    - Add validation annotations for duration (15-180 minutes) and passing score (0-100)
    - Create custom validator to ensure at least one question
    - _Requirements: 2.1, 2.3, 2.4_
  
  - [x] 5.2 Build ExamService and REST controller




    - Create ExamService with CRUD operations
    - Create ExamController with REST endpoints
    - Implement POST /api/exams endpoint to create exams
    - Implement GET /api/exams endpoint with pagination and filtering
    - Implement GET /api/exams/{id} endpoint with @EntityGraph to fetch questions
    - Implement PUT /api/exams/{id} endpoint to update exams



    - Implement DELETE /api/exams/{id} endpoint with check for assignments
    - Add @PreAuthorize("hasRole('RECRUITER')") to all endpoints


    - _Requirements: 2.1, 2.5_
  



  - [x] 5.3 Implement exam-question association endpoints


    - Create POST /api/exams/{id}/questions endpoint to add questions
    - Create DELETE /api/exams/{examId}/questions/{questionId} endpoint






    - Create PUT /api/exams/{id}/questions/reorder endpoint for ordering
    - Add transactional support with @Transactional
    - Validate exam has at least one question before marking active
    - _Requirements: 2.2, 2.3, 2.4, 3.5_








- [ ] 6. Build candidate assignment and notification system
  - [ ] 6.1 Create assignment repository and DTOs
    - Create AssignmentRepository extending JpaRepository
    - Create DTOs: CreateAssignmentDTO, AssignmentResponseDTO
    - Implement UUID token generation utility
    - Add validation for deadline (must be future date)

    - _Requirements: 4.1, 4.4_
  
  - [ ] 6.2 Build AssignmentService and REST controller
    - Create AssignmentService with assignment logic
    - Create AssignmentController with REST endpoints
    - Implement POST /api/exams/{id}/assign endpoint
    - Implement GET /api/assignments endpoint with filtering
    - Create access token validation method
    - Add scheduled task (@Scheduled) to mark expired assignments


    - Add @PreAuthorize annotations for role-based access
    - _Requirements: 4.1, 4.3, 4.4, 4.5_
  
  - [ ] 6.3 Integrate Spring Mail for email notifications
    - Add Spring Boot Starter Mail dependency
    - Configure JavaMailSender in application.yml (SMTP settings)
    - Create EmailService with send email method
    - Create Thymeleaf email templates for exam invitations
    - Implement async email sending with @Async
    - Send email when exam is assigned to candidate
    - Add error handling and retry logic
    - _Requirements: 4.2, 10.2_

- [ ] 7. Develop exam-taking interface backend
  - [ ] 7.1 Create exam session repository and service
    - Create ExamSessionRepository and AnswerRepository extending JpaRepository
    - Create DTOs: StartSessionDTO, SessionResponseDTO, SessionStatusDTO
    - Create ExamSessionService with session management logic
    - Implement session start method (validate token, check deadline, create session)
    - Create ExamSessionController with POST /api/sessions/start endpoint
    - Add @PreAuthorize("hasRole('CANDIDATE')") to candidate endpoints
    - _Requirements: 5.1, 4.3_
  
  - [ ] 7.2 Build answer submission and auto-save
    - Create AnswerService with save answer logic
    - Create DTOs: SubmitAnswerDTO, AnswerResponseDTO
    - Implement POST /api/sessions/{id}/answer endpoint
    - Add @Transactional for immediate persistence
    - Implement optimistic locking with @Version to prevent conflicts
    - Add timestamp tracking with @CreatedDate
    - _Requirements: 5.3_
  
  - [ ] 7.3 Implement exam timer and auto-submission
    - Create GET /api/sessions/{id}/status endpoint returning remaining time
    - Implement scheduled task (@Scheduled) to check for expired sessions
    - Create auto-submission logic when timer expires
    - Implement POST /api/sessions/{id}/submit endpoint for manual submission
    - Add validation to prevent double submission
    - _Requirements: 5.1, 5.5_
  
  - [ ] 7.4 Add activity logging for exam integrity
    - Create ActivityLogDTO for logging events
    - Implement POST /api/sessions/{id}/activity endpoint
    - Store activity logs in JSONB column
    - Create service method to append logs to session
    - Add flag for suspicious activity detection
    - _Requirements: 9.1, 9.2_

- [ ] 8. Implement code execution service
  - [ ] 8.1 Set up Docker-based code execution environment
    - Create Dockerfile for code execution container (OpenJDK, Python, Node.js)
    - Configure resource limits (CPU, memory, timeout) in Docker
    - Create Kubernetes deployment and service YAML for code execution pods
    - Configure pod security policies and network isolation
    - _Requirements: 6.3_
  
  - [ ] 8.2 Build code execution service and API
    - Create CodeExecutionService with Docker Java client
    - Create DTOs: ExecuteCodeDTO, ExecutionResultDTO
    - Implement code execution logic with 10-second timeout
    - Create CodeExecutionController with POST /api/code/execute endpoint
    - Capture stdout, stderr, and exit codes from container
    - Implement language-specific execution commands (java, python, node)
    - Add error handling for compilation and runtime errors
    - _Requirements: 6.3, 6.4_
  
  - [ ] 8.3 Implement test case evaluation
    - Create POST /api/code/test endpoint in CodeExecutionController
    - Implement method to run code against multiple test cases
    - Create test result comparison logic (expected vs actual output)
    - Calculate pass/fail status and points for each test case
    - Return detailed test results with passed/failed counts
    - _Requirements: 6.5_
  
  - [ ] 8.4 Integrate RabbitMQ for async code execution
    - Add Spring AMQP dependency
    - Configure RabbitMQ connection in application.yml
    - Create message queue for code execution jobs
    - Implement @RabbitListener for processing code execution jobs
    - Add job priority and dead letter queue for failed jobs
    - Implement timeout and retry logic with Spring Retry
    - _Requirements: 6.3_

- [ ] 9. Create automated grading system
  - [ ] 9.1 Implement multiple-choice question grading
    - Create GradingService with grading logic
    - Implement method to compare candidate answers with correct answers
    - Calculate points earned for each question
    - Handle edge cases (unanswered questions, invalid answers)
    - Return QuestionResult objects with scores
    - _Requirements: 7.1_
  
  - [ ] 9.2 Implement coding challenge grading
    - Create method to evaluate test case results from code execution
    - Calculate score based on test case pass rate
    - Assign partial credit for partially passing solutions
    - Store test results in QuestionResult
    - _Requirements: 7.2_
  
  - [ ] 9.3 Build exam result calculation and storage
    - Create ExamResultRepository extending JpaRepository
    - Create DTOs: ExamResultDTO, QuestionResultDTO
    - Implement method to calculate total score and percentage
    - Determine pass/fail status based on exam passing threshold
    - Create and save ExamResult entity to database
    - Update Assignment status to COMPLETED with @Transactional
    - _Requirements: 7.3, 7.4, 7.5_
  
  - [ ] 9.4 Implement automatic grading trigger
    - Create @RabbitListener method to process grading jobs
    - Trigger grading job when exam is submitted
    - Implement error handling and retry logic with @Retryable
    - Send notification when grading completes
    - Add logging for grading process
    - _Requirements: 7.5_

- [ ] 10. Build results and analytics dashboard backend
  - [ ] 10.1 Create results service and REST endpoints
    - Create ResultService with result retrieval logic
    - Create ResultController with REST endpoints
    - Implement GET /api/results/{examId} endpoint with pagination
    - Implement GET /api/results/candidate/{candidateId} endpoint
    - Add detailed result view with question breakdown using DTOs
    - Add @PreAuthorize with custom expressions for authorization
    - Use @EntityGraph to optimize query performance
    - _Requirements: 8.1, 8.2_
  
  - [ ] 10.2 Implement analytics calculation service
    - Create AnalyticsService with statistical calculations
    - Implement method to calculate average score using JPA aggregation
    - Calculate pass rate percentage
    - Compute average time taken
    - Create analytics by question (difficulty analysis)
    - Add @Cacheable annotation to cache analytics in Redis
    - Create GET /api/results/{examId}/analytics endpoint
    - _Requirements: 8.3_
  
  - [ ] 10.3 Build CSV export functionality
    - Create ExportService for file generation
    - Implement GET /api/results/{examId}/export endpoint
    - Use OpenCSV or Apache Commons CSV for CSV generation
    - Include all relevant data (candidate info, scores, answers)
    - Integrate AWS S3 SDK or MinIO for object storage
    - Generate pre-signed URL for download
    - Return download link to recruiter
    - Add @Async for non-blocking export
    - _Requirements: 8.5_

- [ ] 11. Develop frontend authentication and routing
  - [ ] 11.1 Set up React project structure
    - Initialize React app with TypeScript and Vite
    - Configure React Router for navigation
    - Set up Tailwind CSS for styling
    - Create folder structure (components, pages, services, hooks, contexts)
    - _Requirements: All frontend requirements_
  
  - [ ] 11.2 Implement authentication context and API client
    - Create AuthContext for managing authentication state
    - Write API client with Axios interceptors for token handling
    - Implement login and logout functions
    - Create token refresh logic
    - Store tokens in localStorage or secure cookies
    - _Requirements: 1.1, 1.5_
  
  - [ ] 11.3 Build login page and protected routes
    - Create LoginPage component with form validation
    - Implement ProtectedRoute component for authorization
    - Create role-based route guards (recruiter vs candidate)
    - Add redirect logic for unauthorized access
    - _Requirements: 1.1, 1.2, 1.3_

- [ ] 12. Build recruiter dashboard and exam management UI
  - [ ] 12.1 Create recruiter dashboard page
    - Build RecruiterDashboard component showing exam list
    - Display exam statistics (total exams, active assignments)
    - Add navigation to exam creation and question bank
    - _Requirements: 2.1, 8.1_
  
  - [ ] 12.2 Implement exam builder interface
    - Create ExamBuilder component with form for exam details
    - Add question selection interface from question bank
    - Implement drag-and-drop for question ordering
    - Add point value assignment for each question
    - Implement form validation and error display
    - Create save and publish functionality
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5_
  
  - [ ] 12.3 Build question bank management UI
    - Create QuestionBankManager component with list view
    - Implement question creation modal with type selection
    - Add search and filter controls (topic, difficulty, tags)
    - Create question edit and delete functionality
    - Add test case editor for coding questions
    - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5_
  
  - [ ] 12.4 Create candidate assignment interface
    - Build CandidateAssignment component
    - Add candidate selection (dropdown or search)
    - Implement deadline picker
    - Display generated access link
    - Show assignment confirmation
    - _Requirements: 4.1, 4.2, 4.4_

- [ ] 13. Develop candidate exam-taking interface
  - [ ] 13.1 Create candidate dashboard
    - Build CandidateDashboard component showing assigned exams
    - Display exam details (title, duration, deadline)
    - Add "Start Exam" button with access validation
    - Show completed exams with results
    - _Requirements: 4.3, 5.1_
  
  - [ ] 13.2 Build exam interface with timer and navigation
    - Create ExamInterface component with countdown timer
    - Implement question display component supporting multiple types
    - Add previous/next navigation buttons
    - Create progress indicator showing answered questions
    - Implement auto-save on answer change
    - Add submit exam confirmation dialog
    - _Requirements: 5.1, 5.2, 5.3, 5.4, 5.5_
  
  - [ ] 13.3 Implement code editor for coding challenges
    - Integrate Monaco Editor component
    - Add language selector (JavaScript, Python, Java)
    - Implement syntax highlighting and auto-completion
    - Create "Run Code" button with output display
    - Show test case results (passed/failed)
    - Display compilation and runtime errors
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5_
  
  - [ ] 13.4 Add exam integrity features
    - Implement full-screen mode on exam start
    - Add full-screen exit warning modal
    - Create activity tracking (tab switches, focus loss)
    - Disable copy/paste on question text
    - Send activity logs to backend
    - _Requirements: 9.1, 9.2, 9.3_

- [ ] 14. Build results and analytics UI
  - [ ] 14.1 Create results dashboard for recruiters
    - Build ResultsViewer component with exam results table
    - Display candidate names, scores, pass/fail status
    - Add sorting and filtering controls
    - Implement detailed result view modal
    - Show question-by-question breakdown
    - Display submitted code for coding challenges
    - _Requirements: 8.1, 8.2, 8.4_
  
  - [ ] 14.2 Implement analytics dashboard
    - Create AnalyticsDashboard component with charts
    - Display average score, pass rate, time taken
    - Add score distribution histogram
    - Show question difficulty analysis
    - Implement CSV export button
    - _Requirements: 8.3, 8.5_
  
  - [ ] 14.3 Create candidate results view
    - Build ResultsView component for candidates
    - Display exam score and pass/fail status
    - Show correct answers for multiple-choice questions
    - Display test case results for coding challenges
    - Add performance feedback
    - _Requirements: 8.1, 8.2_

- [ ] 15. Implement system administration features
  - [ ] 15.1 Build user management backend and UI
    - Create AdminController with user management endpoints
    - Implement GET /api/admin/users endpoint with pagination
    - Implement POST /api/admin/users endpoint for user creation
    - Implement PUT /api/admin/users/{id} endpoint for updates
    - Implement DELETE /api/admin/users/{id} for deactivation
    - Add @PreAuthorize("hasRole('ADMIN')") to all admin endpoints
    - Create admin dashboard UI component with user list
    - Implement user creation form with role selection
    - Add user edit and deactivation functionality
    - Display user activity statistics
    - _Requirements: 10.1, 10.2_
  
  - [ ] 15.2 Create system configuration backend and UI
    - Create ConfigurationService for system settings
    - Store configuration in database or application properties
    - Create GET/PUT /api/admin/config endpoints
    - Build settings page UI for system configuration
    - Add email template editor component
    - Implement session timeout configuration
    - Create default exam settings form
    - _Requirements: 10.3_
  
  - [ ] 15.3 Implement audit logging with Spring AOP
    - Create AuditLog entity and repository
    - Implement @Aspect for logging user actions
    - Create @AuditLog custom annotation for methods
    - Log exam creation, assignment, result access with @Around advice
    - Create GET /api/admin/audit endpoint with filtering
    - Build audit log viewer component
    - Add filtering by user, action type, date range
    - Create statistics service for usage metrics
    - Implement GET /api/admin/statistics endpoint
    - Display active users, total exams, completion rates
    - _Requirements: 10.4, 10.5_

- [ ] 16. Add caching and performance optimizations
  - [ ] 16.1 Implement Redis caching with Spring Cache
    - Configure CacheManager with RedisCacheConfiguration
    - Add @Cacheable annotations to frequently accessed methods (questions, exams)
    - Implement @CacheEvict for cache invalidation on updates
    - Add @CachePut for selective cache updates
    - Create cache warming with @PostConstruct for popular exams
    - Configure cache TTL and eviction policies
    - Add cache metrics with Micrometer
    - _Requirements: All requirements benefit from performance_
  
  - [ ] 16.2 Optimize database queries with JPA
    - Add @EntityGraph to avoid N+1 query problems
    - Implement query result caching with @QueryHints
    - Use Pageable for all list endpoints
    - Add database indexes in migration scripts
    - Enable Hibernate query logging in development
    - Optimize analytics queries with native SQL and @Query
    - Add database connection pool monitoring
    - _Requirements: 3.4, 8.3_
  
  - [ ] 16.3 Implement API rate limiting with Bucket4j
    - Add Bucket4j Spring Boot Starter dependency
    - Configure rate limiting with Redis backend
    - Create @RateLimiter annotation for endpoints
    - Implement per-user rate limits (100 req/min)
    - Add global rate limits for code execution (500 concurrent)
    - Create custom RateLimitExceededException handler
    - Add rate limit headers (X-RateLimit-Remaining, X-RateLimit-Reset)
    - _Requirements: 6.3, 9.4_

- [ ] 17. Set up monitoring and logging
  - [ ] 17.1 Implement structured logging with Logback
    - Configure Logback with JSON encoder for structured logs
    - Add request/response logging with Spring interceptor
    - Create @ControllerAdvice for exception logging with stack traces
    - Configure log levels in application.yml (INFO for prod, DEBUG for dev)
    - Implement log rotation and retention policies
    - Add correlation ID for request tracing with MDC
    - _Requirements: All requirements benefit from logging_
  
  - [ ] 17.2 Add application metrics with Micrometer
    - Add Micrometer and Prometheus dependencies
    - Configure Prometheus endpoint at /actuator/prometheus
    - Create custom metrics with @Timed and @Counted annotations
    - Add metrics for active sessions, code executions, grading jobs
    - Implement API endpoint latency metrics with MeterRegistry
    - Add database connection pool metrics with HikariCP
    - Create custom gauges for queue depth and cache hit rate
    - _Requirements: All requirements benefit from monitoring_
  
  - [ ] 17.3 Configure Spring Boot Actuator health checks
    - Add Spring Boot Actuator dependency
    - Enable health endpoints in application.yml
    - Configure /actuator/health endpoint for load balancer
    - Add custom health indicators for database and Redis
    - Create /actuator/health/readiness for Kubernetes readiness probe
    - Create /actuator/health/liveness for liveness probe
    - Add RabbitMQ health check
    - Configure health endpoint security
    - _Requirements: All requirements depend on system health_

- [ ] 18. Implement deployment configuration
  - [ ] 18.1 Create Docker containers
    - Write Dockerfile for Spring Boot backend (multi-stage build with Maven)
    - Write Dockerfile for React frontend (multi-stage build with Node)
    - Create docker-compose.yml for local development (app, postgres, redis, rabbitmq)
    - Configure environment variables in .env file
    - Add health checks to Docker containers
    - _Requirements: All requirements_
  
  - [ ] 18.2 Set up Kubernetes manifests
    - Create Deployment YAML for Spring Boot API servers
    - Create Deployment YAML for code execution pods
    - Write Service definitions (ClusterIP for internal, LoadBalancer for external)
    - Configure HorizontalPodAutoscaler for API servers (CPU 70%, min 2, max 10)
    - Create ConfigMap for application.yml configuration
    - Create Secret for database credentials and JWT keys
    - Write Ingress YAML for routing and SSL termination
    - Configure PersistentVolumeClaim for PostgreSQL
    - _Requirements: All requirements_
  
  - [ ] 18.3 Configure CI/CD pipeline with GitHub Actions or GitLab CI
    - Create workflow for running tests on pull requests
    - Add Maven build and test stage
    - Create Docker image build and push to registry stage
    - Implement automated deployment to staging environment
    - Add production deployment with manual approval
    - Configure environment-specific variables
    - Add deployment rollback capability
    - _Requirements: All requirements_

- [ ] 19. Write integration and end-to-end tests
  - [ ] 19.1 Create API integration tests with Spring Boot Test
    - Add Spring Boot Test and TestContainers dependencies
    - Configure @SpringBootTest with test database
    - Write integration tests for authentication flow with MockMvc
    - Test exam creation and assignment workflow
    - Test exam-taking and submission flow
    - Test grading and results retrieval
    - Use @Transactional for test isolation
    - _Requirements: All requirements_
  
  - [ ] 19.2 Implement end-to-end tests with Selenium or Playwright
    - Set up E2E testing framework
    - Write E2E test for recruiter creating exam
    - Write E2E test for candidate taking exam
    - Write E2E test for viewing results
    - Test code execution workflow end-to-end
    - Add screenshot capture on test failure
    - _Requirements: All requirements_
  
  - [ ] 19.3 Add performance tests with JMeter or Gatling
    - Set up Gatling for load testing
    - Create load test scenarios for API endpoints
    - Test concurrent exam sessions (100-1000 users)
    - Test code execution under load
    - Measure database query performance with profiling
    - Generate performance reports
    - _Requirements: All requirements with focus on scalability_

- [ ] 20. Final integration and deployment
  - Wire all components together
  - Verify end-to-end workflows (exam creation → assignment → taking → grading → results)
  - Deploy to staging environment
  - Conduct smoke tests on staging
  - Deploy to production with monitoring
  - _Requirements: All requirements_

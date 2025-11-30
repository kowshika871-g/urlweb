# IT Interview Exam Portal - Design Document

## Overview

The IT Interview Exam Portal is a full-stack web application built with a modern architecture separating frontend and backend concerns. The system uses a RESTful API backend with a relational database for data persistence, and a responsive single-page application (SPA) frontend. The architecture supports scalability, security, and maintainability while providing real-time exam experiences for candidates and comprehensive management tools for recruiters.

### Technology Stack

**Frontend:**
- React 18+ with TypeScript for type safety
- React Router for navigation
- Axios for API communication
- Monaco Editor for code editing interface
- Tailwind CSS for styling
- React Query for efficient data fetching and caching

**Backend:**
- Spring Boot 3.x with Java 17+
- Spring Security for authentication and authorization
- Spring Data JPA with Hibernate for ORM
- PostgreSQL with HikariCP connection pooling for relational data storage
- Redis with Spring Data Redis for session management, caching, and rate limiting
- JWT for authentication (using jjwt library)
- Spring Batch or Spring Cloud Task for background job processing
- RabbitMQ or Kafka for message queue
- Kubernetes for container orchestration and code execution

**Infrastructure & Scalability:**
- Load balancer (Nginx or cloud-based) for distributing traffic
- Horizontal scaling with multiple API server instances
- Redis cluster for distributed caching and session storage
- PostgreSQL read replicas for query load distribution
- CDN for static asset delivery
- Message queue (Bull with Redis) for async tasks
- Kubernetes cluster for managing code execution containers
- Auto-scaling based on CPU/memory metrics

**Monitoring & Performance:**
- Prometheus for metrics collection
- Grafana for visualization
- Winston for structured logging
- APM tool (New Relic or DataDog) for performance monitoring

**Additional Services:**
- Email service (SendGrid or AWS SES for reliability)
- Object storage (AWS S3 or equivalent) for file exports and code submissions
- WebSocket server (Socket.io) for real-time exam updates

## Architecture

### High-Level Architecture

```mermaid
graph TB
    subgraph "Client Layer"
        WEB[Web Browsers - 100-1000 concurrent users]
    end
    
    subgraph "CDN & Load Balancing"
        CDN[CDN for Static Assets]
        LB[Load Balancer]
    end
    
    subgraph "Application Layer - Auto-scaled"
        FE[React Frontend on CDN]
        API1[API Server Instance 1]
        API2[API Server Instance 2]
        API3[API Server Instance N]
        WS[WebSocket Server]
    end
    
    subgraph "Caching & Queue Layer"
        REDIS[(Redis Cluster)]
        QUEUE[Bull Queue]
    end
    
    subgraph "Service Layer"
        AUTH[Auth Service]
        EXAM[Exam Service]
        QUESTION[Question Service]
        GRADE[Grading Service]
        CODE[Code Execution Service]
        EMAIL[Email Service]
    end
    
    subgraph "Data Layer"
        DB_PRIMARY[(PostgreSQL Primary)]
        DB_REPLICA1[(PostgreSQL Replica 1)]
        DB_REPLICA2[(PostgreSQL Replica 2)]
        S3[Object Storage S3]
    end
    
    subgraph "Container Orchestration"
        K8S[Kubernetes Cluster]
        PODS[Code Execution Pods]
    end
    
    WEB --> CDN
    WEB --> LB
    CDN --> FE
    LB --> API1
    LB --> API2
    LB --> API3
    LB --> WS
    
    API1 --> REDIS
    API2 --> REDIS
    API3 --> REDIS
    
    API1 --> AUTH
    API1 --> EXAM
    API1 --> QUESTION
    API1 --> GRADE
    
    AUTH --> REDIS
    AUTH --> DB_PRIMARY
    
    EXAM --> REDIS
    EXAM --> DB_PRIMARY
    EXAM --> DB_REPLICA1
    
    QUESTION --> REDIS
    QUESTION --> DB_REPLICA1
    
    GRADE --> QUEUE
    GRADE --> DB_PRIMARY
    
    QUEUE --> CODE
    CODE --> K8S
    K8S --> PODS
    
    EMAIL --> QUEUE
    
    EXAM --> S3
    GRADE --> S3
```

### System Components

1. **Frontend Application**: React SPA handling all user interactions
2. **API Gateway**: Express server routing requests to appropriate services
3. **Authentication Service**: Manages user sessions and authorization
4. **Exam Management Service**: Handles exam CRUD operations
5. **Question Bank Service**: Manages question repository
6. **Grading Service**: Automates scoring and evaluation
7. **Code Execution Service**: Securely runs candidate code
8. **Email Service**: Sends notifications and invitations
9. **Database**: PostgreSQL storing all application data

## Components and Interfaces

### Frontend Components

#### Authentication Module
- **LoginPage**: User login interface
- **AuthContext**: React context for authentication state management
- **ProtectedRoute**: Route wrapper enforcing authentication

#### Recruiter Module
- **RecruiterDashboard**: Overview of exams and candidates
- **ExamBuilder**: Interface for creating/editing exams
- **QuestionBankManager**: CRUD interface for questions
- **CandidateAssignment**: Assign exams to candidates
- **ResultsViewer**: Display exam results and analytics
- **AnalyticsDashboard**: Aggregate statistics and charts

#### Candidate Module
- **CandidateDashboard**: List of assigned exams
- **ExamInterface**: Main exam-taking component
  - **QuestionDisplay**: Renders different question types
  - **CodeEditor**: Monaco-based code editor for coding challenges
  - **Timer**: Countdown timer component
  - **NavigationPanel**: Question navigation and progress
- **ResultsView**: View completed exam results

#### Shared Components
- **Navbar**: Navigation bar with role-based menu
- **Modal**: Reusable modal dialog
- **LoadingSpinner**: Loading state indicator
- **ErrorBoundary**: Error handling wrapper

### Backend API Endpoints (Spring Boot REST Controllers)

#### Authentication Endpoints
```
POST   /api/auth/login
POST   /api/auth/logout
POST   /api/auth/refresh
GET    /api/auth/me
```

#### User Management Endpoints
```
GET    /api/users
POST   /api/users
GET    /api/users/{id}
PUT    /api/users/{id}
DELETE /api/users/{id}
```

#### Exam Endpoints
```
GET    /api/exams
POST   /api/exams
GET    /api/exams/{id}
PUT    /api/exams/{id}
DELETE /api/exams/{id}
POST   /api/exams/{id}/assign
GET    /api/exams/{id}/results
```

#### Question Bank Endpoints
```
GET    /api/questions
POST   /api/questions
GET    /api/questions/{id}
PUT    /api/questions/{id}
DELETE /api/questions/{id}
GET    /api/questions/search
```

#### Exam Session Endpoints
```
POST   /api/sessions/start
GET    /api/sessions/{id}
POST   /api/sessions/{id}/answer
POST   /api/sessions/{id}/submit
GET    /api/sessions/{id}/status
```

#### Code Execution Endpoints
```
POST   /api/code/execute
POST   /api/code/test
```

#### Results Endpoints
```
GET    /api/results/{examId}
GET    /api/results/{examId}/analytics
GET    /api/results/{examId}/export
```

### Service Interfaces (Spring Boot Services)

#### AuthService
```java
public interface AuthService {
    AuthResponse login(String email, String password);
    void logout(String token);
    User verifyToken(String token);
    AuthResponse refreshToken(String refreshToken);
    String hashPassword(String password);
    boolean comparePassword(String password, String hash);
}
```

#### ExamService
```java
public interface ExamService {
    Exam createExam(CreateExamDTO exam);
    Exam getExam(UUID id);
    Exam updateExam(UUID id, UpdateExamDTO updates);
    void deleteExam(UUID id);
    Page<Exam> listExams(ExamFilters filters, Pageable pageable);
    Assignment assignExam(UUID examId, UUID candidateId, LocalDateTime deadline);
}
```

#### QuestionService
```java
public interface QuestionService {
    Question createQuestion(CreateQuestionDTO question);
    Question getQuestion(UUID id);
    Question updateQuestion(UUID id, UpdateQuestionDTO updates);
    void deleteQuestion(UUID id);
    Page<Question> searchQuestions(SearchCriteria criteria, Pageable pageable);
}
```

#### GradingService
```java
public interface GradingService {
    ExamResult gradeExam(UUID sessionId);
    int gradeMultipleChoice(String answer, String correctAnswer);
    GradeResult gradeCodingChallenge(String code, List<TestCase> testCases);
    double calculateTotalScore(List<Answer> answers);
}
```

#### CodeExecutionService
```java
public interface CodeExecutionService {
    ExecutionResult executeCode(String code, String language, String input);
    List<TestResult> runTestCases(String code, String language, List<TestCase> testCases);
    ValidationResult validateSyntax(String code, String language);
}
```

## Data Models (JPA Entities)

### User Entity
```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(nullable = false)
    private String passwordHash;
    
    @Column(nullable = false)
    private String firstName;
    
    @Column(nullable = false)
    private String lastName;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role; // RECRUITER, CANDIDATE, ADMIN
    
    @Column(nullable = false)
    private Boolean isActive = true;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

### Exam Entity
```java
@Entity
@Table(name = "exams")
public class Exam {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(nullable = false)
    private Integer duration; // minutes
    
    @Column(nullable = false)
    private Integer passingScore; // percentage
    
    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;
    
    @OneToMany(mappedBy = "exam", cascade = CascadeType.ALL)
    private List<ExamQuestion> questions;
    
    @Column(nullable = false)
    private Boolean isActive = true;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}

@Entity
@Table(name = "exam_questions")
public class ExamQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne
    @JoinColumn(name = "exam_id")
    private Exam exam;
    
    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;
    
    private Integer orderNum;
    private Integer points;
}
```

### Question Entity
```java
@Entity
@Table(name = "questions")
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionType type; // MULTIPLE_CHOICE, CODING, TEXT
    
    @Column(nullable = false)
    private String topic;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Difficulty difficulty; // EASY, MEDIUM, HARD
    
    @ElementCollection
    private List<String> tags;
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;
    
    @Convert(converter = JsonConverter.class)
    @Column(columnDefinition = "jsonb")
    private List<String> options; // for multiple-choice
    
    private String correctAnswer; // for multiple-choice
    
    @Convert(converter = JsonConverter.class)
    @Column(columnDefinition = "jsonb")
    private List<TestCase> testCases; // for coding
    
    @Column(columnDefinition = "TEXT")
    private String sampleSolution; // for coding
    
    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}

public class TestCase {
    private String input;
    private String expectedOutput;
    private Boolean isHidden;
    private Integer points;
}
```

### Assignment Entity
```java
@Entity
@Table(name = "assignments")
public class Assignment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne
    @JoinColumn(name = "exam_id")
    private Exam exam;
    
    @ManyToOne
    @JoinColumn(name = "candidate_id")
    private User candidate;
    
    @ManyToOne
    @JoinColumn(name = "assigned_by")
    private User assignedBy;
    
    @Column(unique = true, nullable = false)
    private String accessToken;
    
    @Column(nullable = false)
    private LocalDateTime deadline;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignmentStatus status; // PENDING, IN_PROGRESS, COMPLETED, EXPIRED
    
    @CreatedDate
    private LocalDateTime createdAt;
}
```

### ExamSession Entity
```java
@Entity
@Table(name = "exam_sessions")
public class ExamSession {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @OneToOne
    @JoinColumn(name = "assignment_id")
    private Assignment assignment;
    
    @ManyToOne
    @JoinColumn(name = "candidate_id")
    private User candidate;
    
    @ManyToOne
    @JoinColumn(name = "exam_id")
    private Exam exam;
    
    @Column(nullable = false)
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL)
    private List<Answer> answers;
    
    @Convert(converter = JsonConverter.class)
    @Column(columnDefinition = "jsonb")
    private List<ActivityLog> activityLog;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status; // ACTIVE, SUBMITTED, AUTO_SUBMITTED
}

@Entity
@Table(name = "answers")
public class Answer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne
    @JoinColumn(name = "session_id")
    private ExamSession session;
    
    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;
    
    @Column(columnDefinition = "TEXT")
    private String answer;
    
    @Column(columnDefinition = "TEXT")
    private String code;
    
    private String language;
    
    @CreatedDate
    private LocalDateTime submittedAt;
}

public class ActivityLog {
    private LocalDateTime timestamp;
    private ActivityEvent event; // TAB_SWITCH, FOCUS_LOSS, FULLSCREEN_EXIT, ANSWER_SAVED
    private String details;
}
```

### ExamResult Entity
```java
@Entity
@Table(name = "exam_results")
public class ExamResult {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @OneToOne
    @JoinColumn(name = "session_id")
    private ExamSession session;
    
    @ManyToOne
    @JoinColumn(name = "exam_id")
    private Exam exam;
    
    @ManyToOne
    @JoinColumn(name = "candidate_id")
    private User candidate;
    
    @Column(nullable = false)
    private Double totalScore;
    
    @Column(nullable = false)
    private Double percentage;
    
    @Column(nullable = false)
    private Boolean passed;
    
    @Convert(converter = JsonConverter.class)
    @Column(columnDefinition = "jsonb", nullable = false)
    private List<QuestionResult> questionResults;
    
    @Column(nullable = false)
    private Integer timeTaken; // minutes
    
    @Column(nullable = false)
    private Boolean flaggedForReview = false;
    
    @CreatedDate
    private LocalDateTime gradedAt;
}

public class QuestionResult {
    private UUID questionId;
    private String answer;
    private String code;
    private Boolean isCorrect;
    private Integer pointsEarned;
    private Integer pointsPossible;
    private List<TestResult> testResults;
}

public class TestResult {
    private TestCase testCase;
    private Boolean passed;
    private String actualOutput;
    private String error;
}
```

### Database Schema

```sql
-- Users table
CREATE TABLE users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  email VARCHAR(255) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  first_name VARCHAR(100) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL CHECK (role IN ('recruiter', 'candidate', 'admin')),
  is_active BOOLEAN DEFAULT true,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Questions table
CREATE TABLE questions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  type VARCHAR(20) NOT NULL CHECK (type IN ('multiple-choice', 'coding', 'text')),
  topic VARCHAR(100) NOT NULL,
  difficulty VARCHAR(20) NOT NULL CHECK (difficulty IN ('easy', 'medium', 'hard')),
  tags TEXT[],
  content TEXT NOT NULL,
  options JSONB,
  correct_answer TEXT,
  test_cases JSONB,
  sample_solution TEXT,
  created_by UUID REFERENCES users(id),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Exams table
CREATE TABLE exams (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  title VARCHAR(255) NOT NULL,
  description TEXT,
  duration INTEGER NOT NULL CHECK (duration BETWEEN 15 AND 180),
  passing_score INTEGER NOT NULL CHECK (passing_score BETWEEN 0 AND 100),
  created_by UUID REFERENCES users(id),
  is_active BOOLEAN DEFAULT true,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Exam questions junction table
CREATE TABLE exam_questions (
  exam_id UUID REFERENCES exams(id) ON DELETE CASCADE,
  question_id UUID REFERENCES questions(id) ON DELETE CASCADE,
  order_num INTEGER NOT NULL,
  points INTEGER NOT NULL,
  PRIMARY KEY (exam_id, question_id)
);

-- Assignments table
CREATE TABLE assignments (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  exam_id UUID REFERENCES exams(id),
  candidate_id UUID REFERENCES users(id),
  assigned_by UUID REFERENCES users(id),
  access_token VARCHAR(255) UNIQUE NOT NULL,
  deadline TIMESTAMP NOT NULL,
  status VARCHAR(20) DEFAULT 'pending' CHECK (status IN ('pending', 'in-progress', 'completed', 'expired')),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Exam sessions table
CREATE TABLE exam_sessions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  assignment_id UUID REFERENCES assignments(id),
  candidate_id UUID REFERENCES users(id),
  exam_id UUID REFERENCES exams(id),
  start_time TIMESTAMP NOT NULL,
  end_time TIMESTAMP,
  status VARCHAR(20) DEFAULT 'active' CHECK (status IN ('active', 'submitted', 'auto-submitted')),
  activity_log JSONB DEFAULT '[]'
);

-- Answers table
CREATE TABLE answers (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  session_id UUID REFERENCES exam_sessions(id) ON DELETE CASCADE,
  question_id UUID REFERENCES questions(id),
  answer TEXT,
  code TEXT,
  language VARCHAR(50),
  submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Exam results table
CREATE TABLE exam_results (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  session_id UUID REFERENCES exam_sessions(id),
  exam_id UUID REFERENCES exams(id),
  candidate_id UUID REFERENCES users(id),
  total_score DECIMAL(5,2) NOT NULL,
  percentage DECIMAL(5,2) NOT NULL,
  passed BOOLEAN NOT NULL,
  question_results JSONB NOT NULL,
  time_taken INTEGER NOT NULL,
  flagged_for_review BOOLEAN DEFAULT false,
  graded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for performance
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_questions_topic ON questions(topic);
CREATE INDEX idx_questions_difficulty ON questions(difficulty);
CREATE INDEX idx_exams_created_by ON exams(created_by);
CREATE INDEX idx_assignments_candidate ON assignments(candidate_id);
CREATE INDEX idx_assignments_status ON assignments(status);
CREATE INDEX idx_exam_sessions_candidate ON exam_sessions(candidate_id);
CREATE INDEX idx_exam_results_exam ON exam_results(exam_id);
CREATE INDEX idx_exam_results_candidate ON exam_results(candidate_id);
```

## Error Handling

### Error Types

```typescript
enum ErrorCode {
  // Authentication errors
  UNAUTHORIZED = 'UNAUTHORIZED',
  INVALID_CREDENTIALS = 'INVALID_CREDENTIALS',
  TOKEN_EXPIRED = 'TOKEN_EXPIRED',
  
  // Authorization errors
  FORBIDDEN = 'FORBIDDEN',
  INSUFFICIENT_PERMISSIONS = 'INSUFFICIENT_PERMISSIONS',
  
  // Validation errors
  VALIDATION_ERROR = 'VALIDATION_ERROR',
  INVALID_INPUT = 'INVALID_INPUT',
  
  // Resource errors
  NOT_FOUND = 'NOT_FOUND',
  ALREADY_EXISTS = 'ALREADY_EXISTS',
  
  // Business logic errors
  EXAM_ALREADY_STARTED = 'EXAM_ALREADY_STARTED',
  EXAM_EXPIRED = 'EXAM_EXPIRED',
  EXAM_TIME_EXCEEDED = 'EXAM_TIME_EXCEEDED',
  
  // System errors
  INTERNAL_ERROR = 'INTERNAL_ERROR',
  DATABASE_ERROR = 'DATABASE_ERROR',
  CODE_EXECUTION_ERROR = 'CODE_EXECUTION_ERROR',
  EMAIL_SEND_ERROR = 'EMAIL_SEND_ERROR'
}

interface ApiError {
  code: ErrorCode
  message: string
  details?: any
  timestamp: Date
}
```

### Error Handling Strategy

1. **Frontend Error Handling**:
   - Global error boundary catches React component errors
   - Axios interceptor handles API errors
   - Display user-friendly error messages
   - Log errors to console in development

2. **Backend Error Handling**:
   - Global error middleware catches all errors
   - Structured error responses with consistent format
   - Log errors with stack traces
   - Return appropriate HTTP status codes

3. **Code Execution Errors**:
   - Timeout after 10 seconds
   - Catch compilation and runtime errors
   - Sanitize error messages before returning to frontend
   - Kill container processes on timeout

## Testing Strategy

### Unit Testing

**Frontend:**
- Test React components with React Testing Library
- Test utility functions and hooks
- Mock API calls with MSW (Mock Service Worker)
- Target 80% code coverage

**Backend:**
- Test service layer functions with Jest
- Mock database calls
- Test API endpoints with supertest
- Target 80% code coverage

### Integration Testing

- Test API endpoints with real database (test database)
- Test authentication flow end-to-end
- Test exam session lifecycle
- Test code execution service with Docker containers

### End-to-End Testing

- Use Playwright or Cypress for E2E tests
- Test critical user flows:
  - Recruiter creates exam and assigns to candidate
  - Candidate takes exam and submits
  - Recruiter views results
- Test on multiple browsers

### Security Testing

- Test authentication and authorization
- Test input validation and sanitization
- Test SQL injection prevention
- Test XSS prevention
- Test code execution sandbox isolation

### Performance Testing

- Load test API endpoints
- Test concurrent exam sessions
- Test code execution under load
- Monitor database query performance

## Security Considerations

### Authentication & Authorization
- JWT tokens with short expiration (15 minutes)
- Refresh tokens stored securely
- Password hashing with bcrypt (10 rounds)
- Role-based access control on all endpoints

### Code Execution Security
- Docker containers with resource limits (CPU, memory, time)
- No network access from containers
- Read-only file system
- Whitelist allowed system calls
- Kill containers after execution

### Data Protection
- HTTPS only in production
- SQL injection prevention with parameterized queries
- XSS prevention with input sanitization
- CSRF protection with tokens
- Rate limiting on API endpoints

### Exam Integrity
- Unique access tokens per assignment
- Activity logging (tab switches, focus loss)
- Randomized question order
- Prevent copy/paste of questions
- Full-screen mode enforcement

## Deployment Architecture

### Development Environment
- Local PostgreSQL database
- Local Redis instance
- Local Docker for code execution
- React dev server on port 3000
- Express server on port 5000

### Production Environment - High Availability Setup

**Infrastructure:**
- Cloud provider: AWS, GCP, or Azure
- Multi-AZ deployment for high availability
- Auto-scaling groups for API servers (min 2, max 10 instances)
- Kubernetes cluster for code execution (min 3 nodes)

**Database Layer:**
- Managed PostgreSQL (AWS RDS, Google Cloud SQL, or Azure Database)
- Primary instance for writes
- 2+ read replicas for query distribution
- Automated backups with point-in-time recovery
- Connection pooling with PgBouncer

**Caching & Session Layer:**
- Redis cluster (3+ nodes) for high availability
- Redis Sentinel for automatic failover
- Separate Redis instances for:
  - Session storage
  - Application cache
  - Rate limiting
  - Queue management

**Load Balancing:**
- Application Load Balancer with health checks
- SSL/TLS termination at load balancer
- Sticky sessions for WebSocket connections
- Auto-scaling based on:
  - CPU utilization > 70%
  - Memory utilization > 80%
  - Active connections > 1000 per instance

**Code Execution:**
- Kubernetes cluster with dedicated node pool
- Resource limits per pod: 1 CPU, 512MB RAM
- Pod auto-scaling based on queue depth
- Network policies for isolation
- Automatic pod cleanup after execution

**Monitoring & Alerts:**
- Prometheus for metrics collection
- Grafana dashboards for visualization
- Alert rules for:
  - API response time > 2 seconds
  - Error rate > 5%
  - Database connection pool exhaustion
  - Redis memory usage > 80%
  - Queue depth > 100 jobs
- Log aggregation with ELK stack or cloud logging

**Performance Targets:**
- API response time: < 200ms (p95)
- Exam loading time: < 1 second
- Code execution time: < 10 seconds
- Support 1000 concurrent exam sessions
- Database query time: < 50ms (p95)
- 99.9% uptime SLA

**Disaster Recovery:**
- Automated database backups every 6 hours
- Cross-region backup replication
- Recovery Time Objective (RTO): 1 hour
- Recovery Point Objective (RPO): 6 hours
- Regular disaster recovery drills

## Future Enhancements

- Video proctoring with webcam
- AI-powered code quality analysis
- Integration with ATS (Applicant Tracking Systems)
- Mobile app for candidates
- Real-time collaboration for pair programming assessments
- Advanced analytics with ML insights
- Multi-language support for UI
- Accessibility improvements (WCAG 2.1 AA compliance)


## Scalability Considerations for 100-1000 Concurrent Users

### Request Distribution
- Load balancer distributes requests across multiple API server instances
- Each API server instance can handle ~200-300 concurrent connections
- Minimum 3-4 API server instances for 1000 concurrent users
- Auto-scaling adds instances during peak load

### Database Optimization
- Read replicas handle all SELECT queries (exam questions, question banks)
- Primary database handles writes only (answers, session updates)
- Connection pooling prevents connection exhaustion
- Database indexes on frequently queried columns
- Query result caching in Redis for 5 minutes

### Session Management
- Redis stores all active exam sessions
- Session data cached to reduce database queries
- WebSocket connections for real-time timer updates
- Heartbeat mechanism to detect disconnected clients

### Code Execution Scaling
- Kubernetes auto-scales code execution pods based on queue depth
- Bull queue manages code execution jobs
- Maximum 50 concurrent code executions per node
- Queue priority: test runs > final submissions
- Timeout and resource limits prevent resource exhaustion

### Caching Strategy
- Redis caches:
  - Exam questions (1 hour TTL)
  - Question bank searches (15 minutes TTL)
  - User sessions (30 minutes TTL)
  - API responses for static data (5 minutes TTL)
- Cache invalidation on data updates
- Cache warming for frequently accessed exams

### Rate Limiting
- Per-user rate limits:
  - API requests: 100 requests/minute
  - Code execution: 10 runs/minute
  - Login attempts: 5 attempts/5 minutes
- Global rate limits:
  - Code execution: 500 concurrent jobs
  - Email sending: 100 emails/minute

### Network Optimization
- CDN serves static assets (React bundle, images, fonts)
- Gzip compression for API responses
- HTTP/2 for multiplexing
- WebSocket for real-time updates (reduces polling)
- Lazy loading for exam questions (load one at a time)

### Database Connection Pooling (HikariCP)
```yaml
# application.yml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
      pool-name: ExamPortalHikariPool
```

### Monitoring Key Metrics
- Active exam sessions count
- API request rate and latency
- Database connection pool usage
- Redis memory usage
- Code execution queue depth
- Error rates by endpoint
- User experience metrics (page load time, exam submission time)

# IT Interview Exam Portal

A comprehensive web-based platform for conducting technical assessments and interviews.

## Features

- **User Management**: Role-based authentication for recruiters, candidates, and administrators
- **Exam Creation**: Flexible exam builder with multiple question types
- **Question Bank**: Reusable question repository with categorization and search
- **Code Execution**: Secure sandbox environment for coding challenges
- **Automated Grading**: Intelligent scoring for multiple-choice and coding questions
- **Real-time Monitoring**: Exam integrity features and activity tracking
- **Analytics Dashboard**: Comprehensive reporting and performance analytics

## Technology Stack

### Backend
- **Framework**: Spring Boot 3.x with Java 17+
- **Database**: PostgreSQL with HikariCP connection pooling
- **Cache**: Redis for session management and caching
- **Security**: Spring Security with JWT authentication
- **Build Tool**: Maven

### Frontend
- **Framework**: React 18+ with TypeScript
- **Build Tool**: Vite
- **Styling**: Tailwind CSS
- **State Management**: React Query for server state
- **Code Editor**: Monaco Editor

### Infrastructure
- **Containerization**: Docker and Docker Compose
- **Database Migrations**: Flyway
- **Monitoring**: Spring Boot Actuator with Prometheus metrics

## Getting Started

### Prerequisites

- Java 17+
- Node.js 18+
- Docker and Docker Compose
- Maven 3.6+

### Local Development Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd it-interview-exam-portal
   ```

2. **Start infrastructure services**
   ```bash
   docker-compose up -d postgres redis rabbitmq
   ```

3. **Backend Setup**
   ```bash
   cd backend
   mvn clean install
   mvn spring-boot:run
   ```
   The backend will be available at `http://localhost:8080`

4. **Frontend Setup**
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   The frontend will be available at `http://localhost:3000`

### Environment Variables

Create a `.env` file in the backend directory:

```env
JWT_SECRET=your-secret-key-here
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password
EMAIL_FROM=noreply@examportal.com
BASE_URL=http://localhost:3000
```

## Project Structure

```
├── backend/                 # Spring Boot backend
│   ├── src/main/java/
│   │   └── com/examportal/
│   │       ├── config/      # Configuration classes
│   │       ├── controller/  # REST controllers
│   │       ├── service/     # Business logic
│   │       ├── repository/  # Data access layer
│   │       ├── entity/      # JPA entities
│   │       ├── dto/         # Data transfer objects
│   │       ├── security/    # Security configuration
│   │       └── exception/   # Exception handling
│   └── src/main/resources/
│       ├── db/migration/    # Flyway migrations
│       └── application.yml  # Configuration
├── frontend/                # React frontend
│   ├── src/
│   │   ├── components/      # Reusable components
│   │   ├── pages/          # Page components
│   │   ├── services/       # API services
│   │   ├── hooks/          # Custom hooks
│   │   ├── contexts/       # React contexts
│   │   ├── types/          # TypeScript types
│   │   └── utils/          # Utility functions
│   └── package.json
└── docker-compose.yml      # Development infrastructure
```

## API Documentation

The API documentation will be available at `http://localhost:8080/swagger-ui.html` once Swagger is configured.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## License

This project is licensed under the MIT License.
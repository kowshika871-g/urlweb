# DeepSeek AI Integration for Question Generation

## Overview
The IT Interview Exam Portal now includes AI-powered question generation using DeepSeek AI API. Recruiters can automatically generate high-quality interview questions based on topics, difficulty levels, and question types.

## Features

### Supported Question Types
1. **Multiple Choice Questions**
   - 4 options per question
   - Correct answer identification
   - Topic-specific content

2. **Coding Challenges**
   - Programming problems with sample solutions
   - Test cases with inputs and expected outputs
   - Support for multiple programming languages

3. **Text/Essay Questions**
   - Open-ended questions
   - Key points that should be covered
   - Scenario-based questions

### Difficulty Levels
- **EASY**: Basic concepts and fundamental knowledge
- **MEDIUM**: Intermediate topics requiring deeper understanding
- **HARD**: Advanced concepts and complex problem-solving

## Setup

### 1. Get DeepSeek API Key
1. Visit [DeepSeek Platform](https://platform.deepseek.com/)
2. Sign up or log in to your account
3. Navigate to API Keys section
4. Create a new API key
5. Copy your API key (starts with `sk-`)

**Your API Key:** `sk-c6effa23d6e6459fb383ea1b3a7fc2c8` (Already configured!)

### 2. Configure the Application
Your DeepSeek API key is already configured in application.yml. For production, use environment variables:

**Option A: Environment Variable (Recommended for Production)**
```bash
export AI_API_KEY=sk-c6effa23d6e6459fb383ea1b3a7fc2c8
```

**Option B: Docker Compose**
```yaml
backend:
  environment:
    AI_API_KEY: sk-c6effa23d6e6459fb383ea1b3a7fc2c8
```

**Option C: application.yml (Current Setup)**
```yaml
app:
  ai:
    api-key: sk-c6effa23d6e6459fb383ea1b3a7fc2c8
    api-url: https://api.deepseek.com/v1/chat/completions
    model: deepseek-chat
```

## API Endpoints

### 1. Generate Questions with AI
**POST** `/api/questions/generate-ai`

**Request Body:**
```json
{
  "topic": "Java Spring Boot",
  "questionTypes": ["MULTIPLE_CHOICE", "CODING", "TEXT"],
  "count": 5,
  "difficulty": "MEDIUM",
  "additionalContext": "Focus on REST APIs and dependency injection"
}
```

**Response:**
```json
[
  {
    "content": "What is the purpose of @Autowired annotation in Spring Boot?",
    "type": "MULTIPLE_CHOICE",
    "topic": "Java Spring Boot",
    "difficulty": "MEDIUM",
    "options": [
      "To create a new bean",
      "To inject dependencies automatically",
      "To define a REST endpoint",
      "To configure database connection"
    ],
    "correctAnswer": "To inject dependencies automatically",
    "tags": ["spring", "dependency-injection", "annotations"]
  },
  {
    "content": "Write a REST controller that handles GET requests to /api/users",
    "type": "CODING",
    "topic": "Java Spring Boot",
    "difficulty": "MEDIUM",
    "sampleSolution": "@RestController\n@RequestMapping(\"/api/users\")\npublic class UserController {\n    @GetMapping\n    public List<User> getUsers() {\n        return userService.getAllUsers();\n    }\n}",
    "testCases": [
      {
        "input": "GET /api/users",
        "expectedOutput": "200 OK with user list",
        "isHidden": false,
        "points": 10
      }
    ],
    "tags": ["rest-api", "controller", "spring-boot"]
  }
]
```

### 2. Save AI-Generated Questions
**POST** `/api/questions/save-ai-generated`

**Request Body:**
```json
[
  {
    "content": "Question content here",
    "type": "MULTIPLE_CHOICE",
    "topic": "Java",
    "difficulty": "EASY",
    "options": ["Option 1", "Option 2", "Option 3", "Option 4"],
    "correctAnswer": "Option 2",
    "tags": ["java", "basics"]
  }
]
```

**Response:** Array of saved `QuestionResponseDTO` objects

## Usage Flow

### For Recruiters

1. **Navigate to Question Bank**
   - Go to the question management section
   - Click "Generate with AI" button

2. **Configure Generation**
   - Enter the topic (e.g., "React Hooks", "Python Data Structures")
   - Select question types (Multiple Choice, Coding, Text)
   - Choose difficulty level
   - Set number of questions (1-10)
   - Add optional context for more specific questions

3. **Review Generated Questions**
   - AI generates questions based on your criteria
   - Review each question for accuracy and relevance
   - Edit questions if needed
   - Select which questions to save

4. **Save to Question Bank**
   - Click "Save Selected Questions"
   - Questions are added to your question bank
   - Use them in exams immediately

## Best Practices

### Topic Specification
- Be specific: "React useState Hook" vs "React"
- Include technology version if relevant: "Python 3.10 async/await"
- Combine related concepts: "SQL Joins and Subqueries"

### Additional Context
Use the `additionalContext` field to:
- Specify focus areas: "Focus on error handling and edge cases"
- Set experience level: "For senior developers with 5+ years experience"
- Define scope: "Only cover basic CRUD operations"

### Question Review
Always review AI-generated questions for:
- Technical accuracy
- Clarity and grammar
- Appropriate difficulty level
- Relevance to your needs
- Test case validity (for coding questions)

## Limitations

1. **Rate Limits**: DeepSeek API has rate limits. Generate questions in batches.
2. **Question Count**: Maximum 10 questions per request to ensure quality.
3. **API Key**: Required for all AI features. DeepSeek offers competitive pricing.
4. **Language**: Currently optimized for English questions.
5. **Credits**: Ensure your DeepSeek account has sufficient credits.

## Troubleshooting

### "DeepSeek AI service is not configured"
- Ensure AI_API_KEY environment variable is set
- Restart the application after setting the key
- Verify the API key starts with `sk-`

### "Failed to generate questions"
- Check your API key is valid (sk-c6effa23d6e6459fb383ea1b3a7fc2c8)
- Verify you haven't exceeded rate limits
- Check internet connectivity
- Review application logs for detailed error messages
- Ensure you have credits in your DeepSeek account

### Poor Question Quality
- Make topic more specific
- Add detailed additional context
- Try different difficulty levels
- Generate fewer questions at once for better quality

## Example Use Cases

### 1. Quick Exam Creation
```json
{
  "topic": "JavaScript ES6 Features",
  "questionTypes": ["MULTIPLE_CHOICE"],
  "count": 10,
  "difficulty": "MEDIUM"
}
```

### 2. Coding Assessment
```json
{
  "topic": "Data Structures and Algorithms",
  "questionTypes": ["CODING"],
  "count": 5,
  "difficulty": "HARD",
  "additionalContext": "Focus on tree and graph algorithms"
}
```

### 3. Mixed Question Set
```json
{
  "topic": "System Design",
  "questionTypes": ["TEXT", "MULTIPLE_CHOICE"],
  "count": 8,
  "difficulty": "HARD",
  "additionalContext": "Scalability and distributed systems"
}
```

## Security Notes

- Never commit API keys to version control
- Use environment variables for production
- Rotate API keys regularly
- Monitor API usage and costs
- Implement rate limiting on your endpoints

## Future Enhancements

- Support for more AI models (OpenAI, Claude, etc.)
- Bulk question generation
- Question difficulty auto-adjustment
- Multi-language support
- Custom prompt templates
- Question quality scoring

## Support

For issues or questions:
1. Check application logs
2. Verify API key configuration
3. Review Gemini API documentation
4. Contact system administrator

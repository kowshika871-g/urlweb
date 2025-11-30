# DeepSeek AI Quick Start Guide

## ✅ Your Setup is Complete!

Your DeepSeek API key is already configured:
- **API Key**: `sk-c6effa23d6e6459fb383ea1b3a7fc2c8`
- **Model**: `deepseek-chat`
- **Endpoint**: `https://api.deepseek.com/v1/chat/completions`

## Quick Test

### 1. Start the Application
```bash
# Start Docker services
docker-compose up -d

# Wait for backend to start (about 30 seconds)
docker-compose logs -f backend
```

### 2. Get Authentication Token
```bash
# Login as recruiter
curl -X POST http://localhost:8082/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "recruiter@examportal.com",
    "password": "recruiter123"
  }'

# Save the accessToken from response
```

### 3. Generate Questions with AI
```bash
curl -X POST http://localhost:8082/api/questions/generate-ai \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "topic": "JavaScript Promises",
    "questionTypes": ["MULTIPLE_CHOICE", "CODING"],
    "count": 3,
    "difficulty": "MEDIUM"
  }'
```

### 4. Expected Response
```json
[
  {
    "content": "What is the purpose of Promise.all() in JavaScript?",
    "type": "MULTIPLE_CHOICE",
    "topic": "JavaScript Promises",
    "difficulty": "MEDIUM",
    "options": [
      "To execute promises sequentially",
      "To execute multiple promises in parallel and wait for all to complete",
      "To execute only the fastest promise",
      "To cancel all promises"
    ],
    "correctAnswer": "To execute multiple promises in parallel and wait for all to complete",
    "tags": ["javascript", "promises", "async"]
  },
  {
    "content": "Write a function that fetches data from multiple APIs using Promise.all()",
    "type": "CODING",
    "topic": "JavaScript Promises",
    "difficulty": "MEDIUM",
    "sampleSolution": "async function fetchMultiple(urls) {\n  const promises = urls.map(url => fetch(url).then(r => r.json()));\n  return await Promise.all(promises);\n}",
    "testCases": [
      {
        "input": "['api1', 'api2']",
        "expectedOutput": "[data1, data2]",
        "isHidden": false,
        "points": 10
      }
    ],
    "tags": ["javascript", "promises", "fetch", "async-await"]
  }
]
```

### 5. Save Generated Questions
```bash
curl -X POST http://localhost:8082/api/questions/save-ai-generated \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '[
    {
      "content": "What is the purpose of Promise.all()?",
      "type": "MULTIPLE_CHOICE",
      "topic": "JavaScript",
      "difficulty": "MEDIUM",
      "options": ["Option 1", "Option 2", "Option 3", "Option 4"],
      "correctAnswer": "Option 2",
      "tags": ["javascript", "promises"]
    }
  ]'
```

## Example Topics to Try

### Easy Questions
- "HTML Basics"
- "CSS Selectors"
- "Python Variables"
- "Git Commands"

### Medium Questions
- "React Hooks"
- "SQL Joins"
- "Java Collections"
- "REST API Design"

### Hard Questions
- "System Design - Microservices"
- "Algorithm Optimization"
- "Database Indexing Strategies"
- "Kubernetes Architecture"

## Tips for Best Results

### 1. Be Specific with Topics
❌ Bad: "Programming"
✅ Good: "Python List Comprehensions"

### 2. Use Additional Context
```json
{
  "topic": "React",
  "questionTypes": ["CODING"],
  "count": 5,
  "difficulty": "HARD",
  "additionalContext": "Focus on custom hooks and performance optimization with useMemo and useCallback"
}
```

### 3. Mix Question Types
```json
{
  "topic": "Node.js Express",
  "questionTypes": ["MULTIPLE_CHOICE", "CODING", "TEXT"],
  "count": 6,
  "difficulty": "MEDIUM"
}
```

## Troubleshooting

### Issue: "Failed to call DeepSeek API"
**Solution**: 
- Check internet connection
- Verify API key is correct
- Check DeepSeek account has credits
- Review backend logs: `docker-compose logs backend`

### Issue: "Gemini AI service is not configured"
**Solution**:
- Restart the backend: `docker-compose restart backend`
- Check application.yml has the correct API key
- Verify environment variables are set

### Issue: Poor Question Quality
**Solution**:
- Make topic more specific
- Add detailed additionalContext
- Generate fewer questions (3-5 instead of 10)
- Try different difficulty levels

## API Pricing

DeepSeek offers competitive pricing:
- **Input**: ~$0.14 per million tokens
- **Output**: ~$0.28 per million tokens

Typical usage:
- Generating 5 questions ≈ 2,000-3,000 tokens
- Cost per request ≈ $0.001 (very affordable!)

## Next Steps

1. ✅ Test the AI generation endpoint
2. ✅ Generate questions for your exams
3. ✅ Review and edit AI-generated questions
4. ✅ Save to question bank
5. ✅ Use in exams

## Support

- **DeepSeek Documentation**: https://platform.deepseek.com/docs
- **API Status**: https://status.deepseek.com/
- **Pricing**: https://platform.deepseek.com/pricing

Your AI-powered question generation is ready to use! 🚀

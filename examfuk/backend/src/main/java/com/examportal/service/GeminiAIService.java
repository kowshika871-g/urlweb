package com.examportal.service;

import com.examportal.dto.question.AIGeneratedQuestionDTO;
import com.examportal.dto.question.GenerateQuestionsRequestDTO;
import com.examportal.entity.enums.Difficulty;
import com.examportal.entity.enums.QuestionType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class GeminiAIService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper;

    @Value("${app.ai.api-key}")
    private String apiKey;

    @Value("${app.ai.api-url:https://api.deepseek.com/v1/chat/completions}")
    private String apiUrl;

    @Value("${app.ai.model:deepseek-chat}")
    private String model;

    public List<AIGeneratedQuestionDTO> generateQuestions(GenerateQuestionsRequestDTO request) {
        try {
            String prompt = buildPrompt(request);
            String response = callGeminiAPI(prompt);
            return parseGeminiResponse(response, request);
        } catch (Exception e) {
            log.error("Failed to generate questions using Gemini AI", e);
            throw new RuntimeException("Failed to generate questions: " + e.getMessage());
        }
    }

    private String buildPrompt(GenerateQuestionsRequestDTO request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Generate ").append(request.getCount()).append(" ");
        prompt.append(request.getDifficulty().toString().toLowerCase()).append(" level ");
        prompt.append("interview questions for the topic: ").append(request.getTopic()).append(".\n\n");

        prompt.append("Question types to generate:\n");
        for (QuestionType type : request.getQuestionTypes()) {
            switch (type) {
                case MULTIPLE_CHOICE:
                    prompt.append("- Multiple choice questions with 4 options\n");
                    break;
                case CODING:
                    prompt.append("- Coding challenges with test cases\n");
                    break;
                case TEXT:
                    prompt.append("- Open-ended text questions\n");
                    break;
            }
        }

        prompt.append("\nFor each question, provide:\n");
        prompt.append("1. Question content\n");
        prompt.append("2. Question type (MULTIPLE_CHOICE, CODING, or TEXT)\n");
        prompt.append("3. For MULTIPLE_CHOICE: 4 options and the correct answer\n");
        prompt.append("4. For CODING: sample solution and 3 test cases with inputs and expected outputs\n");
        prompt.append("5. For TEXT: key points that should be covered in the answer\n");
        prompt.append("6. Suggested tags (comma-separated)\n\n");

        prompt.append("Format the response as JSON array with this structure:\n");
        prompt.append("[\n");
        prompt.append("  {\n");
        prompt.append("    \"content\": \"question text\",\n");
        prompt.append("    \"type\": \"MULTIPLE_CHOICE|CODING|TEXT\",\n");
        prompt.append("    \"options\": [\"option1\", \"option2\", \"option3\", \"option4\"],\n");
        prompt.append("    \"correctAnswer\": \"correct option\",\n");
        prompt.append("    \"sampleSolution\": \"code solution\",\n");
        prompt.append("    \"testCases\": [{\"input\": \"test input\", \"expectedOutput\": \"expected result\", \"isHidden\": false, \"points\": 10}],\n");
        prompt.append("    \"keyPoints\": [\"point1\", \"point2\"],\n");
        prompt.append("    \"tags\": [\"tag1\", \"tag2\"]\n");
        prompt.append("  }\n");
        prompt.append("]\n\n");

        prompt.append("Ensure questions are relevant, clear, and appropriate for ").append(request.getDifficulty()).append(" difficulty level.");

        return prompt.toString();
    }

    private String callGeminiAPI(String prompt) {
        try {
            // DeepSeek API uses OpenAI-compatible format
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", "You are an expert technical interviewer who creates high-quality interview questions. Always respond with valid JSON format.");
            messages.add(systemMessage);
            
            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", prompt);
            messages.add(userMessage);
            
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 4000);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                apiUrl,
                HttpMethod.POST,
                entity,
                String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                return extractTextFromResponse(response.getBody());
            } else {
                throw new RuntimeException("DeepSeek API returned status: " + response.getStatusCode());
            }
        } catch (Exception e) {
            log.error("Error calling DeepSeek API", e);
            throw new RuntimeException("Failed to call DeepSeek API: " + e.getMessage());
        }
    }

    private String extractTextFromResponse(String responseBody) {
        try {
            // DeepSeek uses OpenAI-compatible response format
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode choices = root.get("choices");
            if (choices != null && choices.isArray() && choices.size() > 0) {
                JsonNode message = choices.get(0).get("message");
                if (message != null) {
                    JsonNode content = message.get("content");
                    if (content != null) {
                        return content.asText();
                    }
                }
            }
            throw new RuntimeException("Could not extract text from DeepSeek response");
        } catch (Exception e) {
            log.error("Error parsing DeepSeek response", e);
            throw new RuntimeException("Failed to parse DeepSeek response: " + e.getMessage());
        }
    }

    private List<AIGeneratedQuestionDTO> parseGeminiResponse(String response, GenerateQuestionsRequestDTO request) {
        try {
            // Extract JSON from response (Gemini might wrap it in markdown code blocks)
            String jsonContent = response;
            if (response.contains("```json")) {
                jsonContent = response.substring(response.indexOf("```json") + 7);
                jsonContent = jsonContent.substring(0, jsonContent.indexOf("```"));
            } else if (response.contains("```")) {
                jsonContent = response.substring(response.indexOf("```") + 3);
                jsonContent = jsonContent.substring(0, jsonContent.indexOf("```"));
            }

            jsonContent = jsonContent.trim();

            JsonNode questionsNode = objectMapper.readTree(jsonContent);
            List<AIGeneratedQuestionDTO> questions = new ArrayList<>();

            if (questionsNode.isArray()) {
                for (JsonNode questionNode : questionsNode) {
                    AIGeneratedQuestionDTO question = new AIGeneratedQuestionDTO();
                    question.setContent(questionNode.get("content").asText());
                    question.setType(QuestionType.valueOf(questionNode.get("type").asText()));
                    question.setTopic(request.getTopic());
                    question.setDifficulty(request.getDifficulty());

                    // Parse options for multiple choice
                    if (questionNode.has("options")) {
                        List<String> options = new ArrayList<>();
                        questionNode.get("options").forEach(opt -> options.add(opt.asText()));
                        question.setOptions(options);
                    }

                    // Parse correct answer
                    if (questionNode.has("correctAnswer")) {
                        question.setCorrectAnswer(questionNode.get("correctAnswer").asText());
                    }

                    // Parse sample solution
                    if (questionNode.has("sampleSolution")) {
                        question.setSampleSolution(questionNode.get("sampleSolution").asText());
                    }

                    // Parse test cases
                    if (questionNode.has("testCases")) {
                        List<AIGeneratedQuestionDTO.TestCaseDTO> testCases = new ArrayList<>();
                        questionNode.get("testCases").forEach(tc -> {
                            AIGeneratedQuestionDTO.TestCaseDTO testCase = new AIGeneratedQuestionDTO.TestCaseDTO();
                            testCase.setInput(tc.get("input").asText());
                            testCase.setExpectedOutput(tc.get("expectedOutput").asText());
                            testCase.setIsHidden(tc.has("isHidden") && tc.get("isHidden").asBoolean());
                            testCase.setPoints(tc.has("points") ? tc.get("points").asInt() : 10);
                            testCases.add(testCase);
                        });
                        question.setTestCases(testCases);
                    }

                    // Parse key points
                    if (questionNode.has("keyPoints")) {
                        List<String> keyPoints = new ArrayList<>();
                        questionNode.get("keyPoints").forEach(kp -> keyPoints.add(kp.asText()));
                        question.setKeyPoints(keyPoints);
                    }

                    // Parse tags
                    if (questionNode.has("tags")) {
                        List<String> tags = new ArrayList<>();
                        questionNode.get("tags").forEach(tag -> tags.add(tag.asText()));
                        question.setTags(tags.toArray(new String[0]));
                    }

                    questions.add(question);
                }
            }

            return questions;
        } catch (Exception e) {
            log.error("Error parsing Gemini response", e);
            throw new RuntimeException("Failed to parse AI-generated questions: " + e.getMessage());
        }
    }
}

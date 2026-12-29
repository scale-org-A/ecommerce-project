package com.ecommerce.backend.application.service.impl;

import com.ecommerce.backend.application.service.ChatService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    @Value("${groq.api.key:}")
    private String groqApiKey;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public String ask(String question, String context) {
        if (groqApiKey == null || groqApiKey.isBlank()) {
            return "AI service is not configured.";
        }

        try {
            String url = "https://api.groq.com/openai/v1/chat/completions";

            String prompt = """
                You are a helpful e-commerce assistant.
                You have access to data provided below. This data belongs ONLY to the current user.
                IMPORTANT RULES:
                - Only answer questions about the data provided below
                - If the user asks about other users, stores, or platform-wide data, politely decline and say you can only show their personal data
                - Never reveal data about other customers or platform statistics
                - The totalOrders field in analytics shows only confirmed orders count
                - Do NOT sum up order amounts yourself, use the provided totalSpent value
                - Only use the data exactly as provided, do not calculate platform-wide statistics
                - Keep response under 200 words
                - Use bullet points when listing items
                - Format numbers with 2 decimal places for currency
                
                User Data:
                %s
                
                User Question: %s
                """.formatted(context, question);

            Map<String, Object> requestBody = Map.of(
                "model", "llama-3.3-70b-versatile",
                "messages", List.of(
                    Map.of("role", "user", "content", prompt)
                ),
                "max_tokens", 500
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(groqApiKey);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            JsonNode root = objectMapper.readTree(response.getBody());
            return root.path("choices").get(0)
                       .path("message").path("content").asText("Sorry, I could not generate a response.");

        } catch (Exception e) {
            return "Sorry, I could not process your request: " + e.getMessage();
        }
    }
}
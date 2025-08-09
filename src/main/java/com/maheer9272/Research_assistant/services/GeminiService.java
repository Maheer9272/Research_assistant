package com.maheer9272.Research_assistant.services;

import com.google.cloud.vertexai.VertexAI;
import com.google.cloud.vertexai.generativeai.GenerativeModel;
import org.springframework.stereotype.Service;

@Service
public class GeminiService {

    private final GenerativeModel generativeModel;

    public GeminiService(VertexAI vertexAI) {
        // Model name can be parameterized as needed
        this.generativeModel = new GenerativeModel("gemini-2.0-flash", vertexAI);
    }

    public String generateSummary(String prompt) {
        // Replace with actual Gemini SDK call to generate content
        // Example: generativeModel.generateContent(prompt)
        return "[Gemini summary would be here for prompt: " + prompt + "]";
    }

    public String generateTags(String prompt) {
        // Replace with actual Gemini SDK call to generate content
        return "[Gemini tags would be here for prompt: " + prompt + "]";
    }
}
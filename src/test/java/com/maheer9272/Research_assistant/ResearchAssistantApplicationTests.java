package com.maheer9272.Research_assistant;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.vertexai.gemini.VertexAiGeminiChatModel;

@SpringBootTest
class ResearchAssistantApplicationTests {

    /**
     * This is a special configuration class that is ONLY used for this test.
     * It defines a bean that will override the "real" VertexAiGeminiChatModel bean,
     * allowing the application context to load without needing real credentials.
     */
    @Configuration
    static class TestConfig {
        @Bean
        public VertexAiGeminiChatModel vertexAiGeminiChatModel() {
            // Use Mockito to create a "fake" mock of the Gemini model.
            return Mockito.mock(VertexAiGeminiChatModel.class);
        }
    }

    @Test
    void contextLoads() {
        // This test will now pass using the modern, non-deprecated approach.
        // It successfully loads the application context by using the mock bean defined above.
    }
}
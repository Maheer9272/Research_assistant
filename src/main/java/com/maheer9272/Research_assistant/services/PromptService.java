package com.maheer9272.Research_assistant.services;

import org.springframework.stereotype.Service;

@Service
public class PromptService {

    private static final String SUMMARY_TEMPLATE = """
            Summarize the following document in 150-200 words. Highlight main topic, key findings, two examples/data points, and clearly conclude.
            Document: %s
            """;

    private static final String TAGS_TEMPLATE = """
            Generate exactly 5-10 research tags (comma-separated, 1-3 words each) that best describe the provided document.
            Return ONLY the tags as a comma-separated list, nothing else.
            Example format: machine learning, data analysis, neural networks, AI research, deep learning
            Document: %s
            """;

    public String buildSummaryPrompt(String text) {
        return String.format(SUMMARY_TEMPLATE, text);
    }

    public String buildTagsPrompt(String text) {
        return String.format(TAGS_TEMPLATE, text);
    }
}
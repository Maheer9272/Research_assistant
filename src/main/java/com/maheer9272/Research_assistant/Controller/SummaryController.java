package com.maheer9272.Research_assistant.Controller;

import com.maheer9272.Research_assistant.dto.SummaryResponse;
import com.maheer9272.Research_assistant.dto.ErrorResponse;
import com.maheer9272.Research_assistant.services.FileProcessingService;
import com.maheer9272.Research_assistant.services.GeminiService;
import com.maheer9272.Research_assistant.services.PromptService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.util.concurrent.CompletableFuture;

@RestController
@AllArgsConstructor
@RequestMapping("/api/summary")
public class SummaryController {

    private final FileProcessingService fileProcessingService;
    private final PromptService promptService;
    private final GeminiService geminiService;

    @Operation(summary = "Upload a file and generate a summary", description = "Extracts text from a file and generates a summary using the Gemini model.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Summary generated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid file input"),
            @ApiResponse(responseCode = "500", description = "Server error during processing")
    })
    @PostMapping("/upload")
    public CompletableFuture<ResponseEntity<?>> uploadAndSummarize(@RequestParam("file") MultipartFile file) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (file == null || file.isEmpty()) {
                    return ResponseEntity.badRequest()
                            .body(new ErrorResponse("File cannot be null or empty"));
                }
                String text = fileProcessingService.extractTextFromFile(file);
                String prompt = promptService.buildSummaryPrompt(text);
                String summary = geminiService.generateSummary(prompt);

                // Only pass the summary, no promptUsed field
                SummaryResponse response = new SummaryResponse(summary);
                return ResponseEntity.ok(response);

            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Invalid file: " + e.getMessage()));
            } catch (Exception e) {
                return ResponseEntity.status(500)
                        .body(new ErrorResponse("Failed to process file: " + e.getMessage()));
            }
        });
    }
}
package com.maheer9272.Research_assistant.Controller;

import com.maheer9272.Research_assistant.dto.ErrorResponse;
import com.maheer9272.Research_assistant.dto.TagResponse;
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

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@AllArgsConstructor
@RequestMapping("/api/tags")
public class TagController {

    private final FileProcessingService fileProcessingService;
    private final PromptService promptService;
    private final GeminiService geminiService;

    @Operation(summary = "Generate tags from a file", description = "Extracts text from an uploaded file and generates 5–10 research tags using the Gemini model.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tags generated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid file input"),
            @ApiResponse(responseCode = "500", description = "Server error during tag generation")
    })
    @PostMapping
    public CompletableFuture<ResponseEntity<?>> generateTags(@RequestParam("file") MultipartFile file) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (file == null || file.isEmpty()) {
                    return ResponseEntity.badRequest()
                            .body(new ErrorResponse("File cannot be null or empty"));
                }
                String extractedText = fileProcessingService.extractTextFromFile(file);
                if (extractedText.length() > 100_000) {
                    extractedText = extractedText.substring(0, 100_000);
                }
                String prompt = promptService.buildTagsPrompt(extractedText);
                String tagsString = geminiService.generateTags(prompt);

                if (tagsString == null || tagsString.isBlank()) {
                    return ResponseEntity.status(500)
                            .body(new ErrorResponse("Gemini returned no tags for: " + file.getOriginalFilename()));
                }

                // Limit to maximum 10 tags
                List<String> tags = Arrays.stream(tagsString.split(","))
                        .map(String::trim)
                        .filter(tag -> !tag.isEmpty())
                        .limit(10)  // Limit to 10 tags max
                        .toList();

                // Only pass the tags, no promptUsed field
                TagResponse response = new TagResponse(tags);
                return ResponseEntity.ok(response);

            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Invalid file: " + e.getMessage()));
            } catch (Exception e) {
                assert file != null;
                return ResponseEntity.status(500)
                        .body(new ErrorResponse("Error processing '" + file.getOriginalFilename() + "': " + e.getMessage()));
            }
        });
    }
}
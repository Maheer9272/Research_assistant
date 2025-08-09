package com.maheer9272.Research_assistant.Controller;

import com.maheer9272.Research_assistant.dto.UploadRequest;
import com.maheer9272.Research_assistant.dto.UploadResponse;
import com.maheer9272.Research_assistant.services.FileProcessingService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@AllArgsConstructor
@RequestMapping("/api/upload")
public class UploadController {

    private final FileProcessingService fileProcessingService;

    @Operation(summary = "Upload a file and extract text", description = "Extracts text from an uploaded file using Apache Tika.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Text extracted successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid file input"),
            @ApiResponse(responseCode = "500", description = "Server error during file processing")
    })
    @PostMapping
    public CompletableFuture<ResponseEntity<?>> uploadFileAndExtractText(
            @ModelAttribute UploadRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                var file = request.getFile();
                if (file == null || file.isEmpty()) {
                    Map<String, String> errorResponse = new HashMap<>();
                    errorResponse.put("error", "File cannot be null or empty");
                    return ResponseEntity.badRequest().body(errorResponse);
                }

                String extractedText = fileProcessingService.extractTextFromFile(file);
                UploadResponse response = new UploadResponse(file.getOriginalFilename(), extractedText);
                return ResponseEntity.ok(response);

            } catch (IllegalArgumentException e) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Invalid file: " + e.getMessage());
                return ResponseEntity.badRequest().body(errorResponse);
            } catch (Exception e) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Failed to process file '" + request.getFile().getOriginalFilename() + "': " + e.getMessage());
                return ResponseEntity.status(500).body(errorResponse);
            }
        });
    }
}
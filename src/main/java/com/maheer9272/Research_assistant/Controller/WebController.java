package com.maheer9272.Research_assistant.Controller;

import com.maheer9272.Research_assistant.services.FileProcessingService;
import com.maheer9272.Research_assistant.services.GeminiService;
import com.maheer9272.Research_assistant.services.PromptService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@AllArgsConstructor
public class WebController {

    private final FileProcessingService fileProcessingService;
    private final PromptService promptService;
    private final GeminiService geminiService;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        try {
            if (file == null || file.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Please select a file to upload.");
                return "redirect:/";
            }

            // Extract text from file
            String text = fileProcessingService.extractTextFromFile(file);

            // Generate prompt
            String prompt = promptService.buildSummaryPrompt(text);

            // Generate summary using Gemini
            String summary = geminiService.generateSummary(prompt);

            // Add attributes to be displayed in modal
            redirectAttributes.addFlashAttribute("success", true);
            redirectAttributes.addFlashAttribute("fileName", file.getOriginalFilename());
            redirectAttributes.addFlashAttribute("summary", summary);

            return "redirect:/";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "Invalid file: " + e.getMessage());
            return "redirect:/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to process file: " + e.getMessage());
            return "redirect:/";
        }
    }
}
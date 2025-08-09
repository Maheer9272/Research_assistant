package com.maheer9272.Research_assistant.dto;

import org.springframework.web.multipart.MultipartFile;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UploadRequest {

    private MultipartFile file;
    private String prompt;
}
package com.maheer9272.Research_assistant.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TagResponse {
    private List<String> tags;

    @JsonIgnore
    private String promptUsed; // This field will not appear in JSON response

    public TagResponse(List<String> tags) {
        this.tags = tags;
    }
}
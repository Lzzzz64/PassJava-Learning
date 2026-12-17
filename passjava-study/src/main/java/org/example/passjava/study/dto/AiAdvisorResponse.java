package org.example.passjava.study.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class AiAdvisorResponse {
    @JsonProperty("conversation_id")
    private UUID conversationId;
    private String answer;
    @JsonProperty("tools_used")
    private List<String> toolsUsed;
    @JsonProperty("generated_practices")
    private List<AiPracticeResponse> generatedPractices;
}


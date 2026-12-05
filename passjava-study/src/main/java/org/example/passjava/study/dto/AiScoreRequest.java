package org.example.passjava.study.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AiScoreRequest {
    @NotBlank
    @Size(min = 1, max = 2000)
    private String question;

    @JsonProperty("reference_answer")
    @NotBlank
    @Size(min = 1, max = 2000)
    private String referenceAnswer;

    @JsonProperty("user_answer")
    @NotBlank
    @Size(min = 1, max = 2000)
    private String userAnswer;
}

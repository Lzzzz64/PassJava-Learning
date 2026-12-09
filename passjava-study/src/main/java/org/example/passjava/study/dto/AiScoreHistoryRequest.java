package org.example.passjava.study.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NonNull;

@Data
public class AiScoreHistoryRequest {
    @NotBlank
    Long id;

    @NotBlank
    @Pattern(regexp = "BANK|AI")
    private String questionSource;
}

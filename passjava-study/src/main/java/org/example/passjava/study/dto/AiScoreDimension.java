package org.example.passjava.study.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AiScoreDimension {
    @NotBlank
    @Min(0)
    private int score;

    @NotBlank
    private String reason;
}

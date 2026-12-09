package org.example.passjava.study.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class AiPracticeRequest {
    private String knowledge;

    private String difficulty = "medium";

    private Integer count = 3;
}

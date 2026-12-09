package org.example.passjava.study.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
//前端传来的数据
public class SubmitAnswerRequest {
    @NotNull
    private Long questionId;

    @NotBlank
    @Size(max = 5000)
    private String userAnswer;

    @NotBlank
    @Pattern(regexp = "BANK|AI")
    private String questionSource;
}

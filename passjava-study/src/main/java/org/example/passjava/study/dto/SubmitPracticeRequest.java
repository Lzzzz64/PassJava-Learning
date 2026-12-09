package org.example.passjava.study.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
// 前端传来的数据
@Data
public class SubmitPracticeRequest {
    @NotBlank
    @Size(max = 200)
    private String knowledge;

    @NotBlank
    @Pattern(regexp = "easy|medium|hard")
    private String difficulty = "medium";

    @NotNull
    @Min(1)
    @Max(5)
    private Integer count = 3;
}

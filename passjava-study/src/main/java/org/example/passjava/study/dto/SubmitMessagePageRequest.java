package org.example.passjava.study.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.NonNull;

import java.util.UUID;

@Data
public class SubmitMessagePageRequest {
    @Min(value = 1, message = "页码不能小于1")
    private Long page = 1L;

    @Min(value = 1, message = "页码不能小于1")
    @Max(value = 100, message = "页码不能大于100")
    private Long size = 10L;

    @NonNull
    private UUID conversationId;
}

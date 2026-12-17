package org.example.passjava.study.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

@Data
public class SubmitAdvisorRequest {
    /**
     * 会话ID。
     * 为null时，后端创建一个新会话。
     */
    private UUID conversationId;

    @NotBlank
    @Size(max = 3000)
    private String message;
}

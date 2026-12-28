package org.example.passjava.study.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.example.passjava.study.entity.AiAdvisorHistoryMessage;
import org.example.passjava.study.vo.AnswerOverviewVO;
import org.example.passjava.study.vo.KnowledgeAnalysisVO;

import java.util.List;
import java.util.UUID;

@Data
public class AiAdvisorRequest {
    @JsonProperty("user_id")
    private Long userId;

    @JsonProperty("conversation_id")
    private UUID conversationId;

    private String message;

    private AnswerOverviewVO overview;

    @JsonProperty("knowledge_analysis")
    private KnowledgeAnalysisVO knowledgeAnalysis;

    /**
     * Redis Checkpoint过期时恢复的历史消息
     */
    @JsonProperty("history_messages")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<AiAdvisorHistoryMessage> historyMessages;
}

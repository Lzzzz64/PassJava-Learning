package org.example.passjava.study.vo;

import lombok.Data;

import java.util.List;
import java.util.UUID;
// 返回给前端，题目不需要详细的
@Data
public class AgentChatVO {
    private UUID conversationId;
    private String answer;
    private List<String> toolsUsed;

    private List<GeneratedQuestionVO> questions;
}

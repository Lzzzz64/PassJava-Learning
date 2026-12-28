package org.example.passjava.study.component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.example.passjava.study.entity.AiAdvisorHistoryMessage;
import org.example.passjava.study.entity.SmsAiMessage;
import org.example.passjava.study.enums.AiMessageRole;
import org.example.passjava.study.mapper.SmsAiMessageMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class AiAdvisorHistoryLoader {
    @Autowired
    private SmsAiMessageMapper smsAiMessageMapper;
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 最近10轮完整问答
     */
    private static final int HISTORY_TURN_LIMIT = 10;

    /**
     * 与Python单条消息长度限制保持一致
     */
    private static final int MAX_CONTENT_LENGTH = 20000;


    // ==========================================
    // 1. 加载历史消息
    // ==========================================

    public List<AiAdvisorHistoryMessage> loadHistory(
            Long userId, String conversationId, String currentTurnId) {

        List<SmsAiMessage> messages = smsAiMessageMapper.selectRecentCompletedMessages(
                        userId, conversationId, currentTurnId, HISTORY_TURN_LIMIT);

        List<AiAdvisorHistoryMessage> history = new ArrayList<>();

        for (SmsAiMessage message : messages) {

            String content = buildContent(message);

            history.add(new AiAdvisorHistoryMessage(message.getRole(), content));
        }

        log.info(
                "AI历史消息加载完成，conversationId={}, count={}",
                conversationId,
                history.size()
        );

        return history;
    }


    // ==========================================
    // 2. 构建历史消息内容
    // ==========================================

    private String buildContent(
            SmsAiMessage message
    ) {

        String content = message.getContent() == null
                ? ""
                : message.getContent();

        // USER消息直接返回文本
        if (AiMessageRole.USER.name().equals(message.getRole())) {
            return limitContent(content);
        }

        // ASSISTANT消息尝试恢复专项练习题
        String practiceContent = extractPracticeContent(message.getPayload());

        if (!practiceContent.isBlank()) {

            content = content
                    + "\n"
                    + practiceContent;
        }

        return limitContent(content);
    }


    // ==========================================
    // 3. 提取专项练习题
    // ==========================================

    private String extractPracticeContent(String payload) {

        if (payload == null || payload.isBlank()) {
            return "";
        }

        try {

            JsonNode root = objectMapper.readTree(payload);

            // 获取专项练习题列表
            JsonNode questions = root.path("questions");

            if (!questions.isArray() || questions.isEmpty()) {
                return "";
            }

            StringBuilder builder = new StringBuilder();

            int index = 1;

            for (JsonNode question : questions) {

                // 获取题目标题
                String title = question.path("title")
                        .asText("");

                if (title.isBlank()) {
                    continue;
                }

                // 获取目标知识点
                String knowledge = question.path("targetKnowledge")
                        .asText("");

                // 获取题目难度
                String difficulty = question.path("difficulty")
                        .asText("");

                if (index == 1) {
                    builder.append("本轮生成的专项练习题：\n");
                }

                builder.append(index++)
                        .append(". ")
                        .append(title);

                if (!knowledge.isBlank()) {
                    builder.append("（知识点：")
                            .append(knowledge)
                            .append("）");
                }

                if (!difficulty.isBlank()) {
                    builder.append("（难度：")
                            .append(difficulty)
                            .append("）");
                }

                builder.append("\n");
            }

            return builder.toString();

        } catch (JsonProcessingException e) {

            log.warn("历史专项练习题JSON解析失败", e);

            return "";
        }
    }


    // ==========================================
    // 4. 限制单条消息长度
    // ==========================================

    private String limitContent(String content) {

        if (content == null || content.isBlank()) {

            return "[历史消息无可恢复文本]";
        }

        if (content.codePointCount(
                0,
                content.length()
        ) <= MAX_CONTENT_LENGTH) {

            return content;
        }

        int end = content.offsetByCodePoints(
                0,
                MAX_CONTENT_LENGTH
        );

        return content.substring(0, end);
    }
}
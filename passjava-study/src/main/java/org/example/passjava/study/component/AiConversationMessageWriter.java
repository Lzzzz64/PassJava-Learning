package org.example.passjava.study.component;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

import org.example.passjava.study.dto.AiAdvisorResponse;
import org.example.passjava.study.dto.AiPracticeResponse;
import org.example.passjava.study.entity.SmsAiConversation;
import org.example.passjava.study.entity.SmsAiMessage;
import org.example.passjava.study.enums.AiMessageRole;
import org.example.passjava.study.mapper.SmsAiConversationMapper;
import org.example.passjava.study.mapper.SmsAiMessageMapper;

import org.example.passjava.study.service.impl.SmsGeneratedQuestionServiceImpl;
import org.example.passjava.study.vo.AgentChatVO;
import org.example.passjava.study.vo.GeneratedQuestionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;

@Component
public class AiConversationMessageWriter {
    @Autowired
    private SmsAiConversationMapper smsAiConversationMapper;
    @Autowired
    private SmsAiMessageMapper smsAiMessageMapper;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private SmsGeneratedQuestionServiceImpl smsGeneratedQuestionServiceImpl;

    // ==========================================
    // 1. 保存用户消息
    // ==========================================

    @Transactional
    public void saveUserMessage(Long userId, String conversationId, String turnId, String content) {
        SmsAiConversation conversation = requireOwnedForUpdate(userId, conversationId);

        Date now = new Date();

        // 判断是否为第一条用户消息
        Long count = smsAiMessageMapper.selectCount(
                new LambdaQueryWrapper<SmsAiMessage>()
                        .eq(
                                SmsAiMessage::getConversationId,
                                conversationId
                        )
                        .eq(
                                SmsAiMessage::getRole,
                                AiMessageRole.USER.name()
                        )
        );

        // 创建并保存用户消息
        SmsAiMessage message = new SmsAiMessage();
        message.setConversationId(conversationId);
        message.setTurnId(turnId);
        message.setRole(AiMessageRole.USER.name());
        message.setContent(content);
        message.setCreateTime(now);
        smsAiMessageMapper.insert(message);

        // 第一条消息自动生成标题
        if (count == 0 && "新会话".equals(conversation.getTitle())) {
            conversation.setTitle(generateTitle(content));
        }

        // 更新会话时间
        conversation.setLastMessageTime(now);
        conversation.setUpdateTime(now);
        smsAiConversationMapper.updateById(conversation);
    }

    // ==========================================
    // 2. 保存AI回复，同时保存生成的个性化ai题目，确保原子性
    // ==========================================
    @Transactional
    public AgentChatVO saveAssistantMessageAndPractices(Long userId, String conversationId,
                                                        String turnId, AiAdvisorResponse response) {
        SmsAiConversation conversation = requireOwnedForUpdate(userId, conversationId);
        Date now = new Date();
        String content = response.getAnswer();

        // 保存agent生成的个性化题目
        List<AiPracticeResponse> practices = response.getGeneratedPractices();
        List<GeneratedQuestionVO> generatedQuestionVOList = new ArrayList<>();
        if (practices != null) {
            int totalQuestions = practices.stream()
                    .filter(Objects::nonNull)
                    .mapToInt(practice ->
                            practice.getQuestions() == null
                                    ? 0
                                    : practice.getQuestions().size()
                    )
                    .sum();

            if (totalQuestions > 5) {
                throw new IllegalStateException(
                        "单轮生成题目数量超过限制"
                );
            }

            for (AiPracticeResponse practice : practices) {
                List<GeneratedQuestionVO> generatedQuestionVOS =
                        smsGeneratedQuestionServiceImpl.savePracticeQuestion(practice, userId);
                generatedQuestionVOList.addAll(generatedQuestionVOS);
            }
        }

        AgentChatVO agentChatVO = new AgentChatVO();
        agentChatVO.setConversationId(UUID.fromString(conversationId));
        agentChatVO.setAnswer(response.getAnswer());
        agentChatVO.setToolsUsed(response.getToolsUsed());
        agentChatVO.setQuestions(generatedQuestionVOList);

        // 保存ai回复
        SmsAiMessage message = new SmsAiMessage();
        message.setConversationId(conversationId);
        message.setTurnId(turnId);
        message.setRole(AiMessageRole.ASSISTANT.name());
        message.setContent(content == null ? "" : content);
        message.setPayload(serializePayload(agentChatVO));
        message.setCreateTime(now);
        smsAiMessageMapper.insert(message);

        // 更新会话最近活跃时间
        conversation.setLastMessageTime(now);
        conversation.setUpdateTime(now);
        smsAiConversationMapper.updateById(conversation);

        return agentChatVO;
    }

    // ==========================================
    // 3. 校验会话并加行锁
    // ==========================================

    private SmsAiConversation requireOwnedForUpdate(Long userId, String conversationId) {
        SmsAiConversation conversation =
                smsAiConversationMapper.selectOwnedForUpdate(userId, conversationId);

        if (conversation == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "会话不存在"
            );
        }

        return conversation;
    }

    // ==========================================
    // 4. 自动生成会话标题
    // ==========================================

    private String generateTitle(String content) {

        String title = content
                .strip()
                .replaceAll("\\s+", " ");

        if (title.isEmpty()) {

            return "新会话";
        }

        int maxLength = 20;

        if (title.codePointCount(
                0, title.length()
        ) <= maxLength) {

            return title;
        }

        int end = title.offsetByCodePoints(
                0,
                maxLength
        );

        return title.substring(0, end) + "...";
    }

    // ==========================================
    // 5. 序列化结构化数据
    // ==========================================

    private String serializePayload(Object payload) {

        if (payload == null) {

            return null;
        }

        try {

            return objectMapper.writeValueAsString(
                    payload
            );

        } catch (JsonProcessingException e) {

            throw new IllegalStateException(
                    "AI回复数据序列化失败",
                    e
            );
        }
    }
}
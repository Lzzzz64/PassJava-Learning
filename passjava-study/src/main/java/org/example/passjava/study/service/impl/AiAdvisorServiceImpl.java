package org.example.passjava.study.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.example.passjava.study.component.AiAdvisorHistoryLoader;
import org.example.passjava.study.component.AiConversationLock;
import org.example.passjava.study.component.AiConversationMessageWriter;
import org.example.passjava.study.component.AiRequestGuard;
import org.example.passjava.study.dto.AiAdvisorRequest;
import org.example.passjava.study.dto.AiAdvisorResponse;
import org.example.passjava.study.dto.AiPracticeResponse;
import org.example.passjava.study.dto.SubmitAdvisorRequest;
import org.example.passjava.study.entity.AiAdvisorHistoryMessage;
import org.example.passjava.study.entity.SmsAiConversation;
import org.example.passjava.study.enums.AiAction;
import org.example.passjava.study.feign.AiAdvisorFeignClient;
import org.example.passjava.study.mapper.SmsAiConversationMapper;
import org.example.passjava.study.service.*;
import org.example.passjava.study.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class AiAdvisorServiceImpl implements AiAdvisorService {
    @Autowired
    private SmsAiDailyUsageService smsAiDailyUsageService;
    @Autowired
    private AiAdvisorFeignClient aiAdvisorFeignClient;
    @Autowired
    private AiAnswerService aiAnswerService;
    @Autowired
    private SmsGeneratedQuestionServiceImpl smsGeneratedQuestionServiceImpl;
    @Autowired
    private AiRequestGuard aiRequestGuard;
    @Autowired
    private SmsAiConversationService smsAiConversationService;
    @Autowired
    private AiConversationMessageWriter aiConversationMessageWriter;
    @Autowired
    private AiConversationLock aiConversationLock;
    @Autowired
    private AiAdvisorHistoryLoader aiAdvisorHistoryLoader;
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 和agent聊天
     *
     * @param request
     * @param userId
     * @return
     */
    @Override
    public AgentChatVO chat(SubmitAdvisorRequest request, Long userId) {
        // 1. 校验会话归属，获取数据库中的会话ID
        SmsAiConversation conversation =
                smsAiConversationService.requireOwnedConversation(
                        userId,
                        request.getConversationId().toString()
                );

        String conversationId =
                conversation.getConversationId();

        // 2. 获取会话分布式锁
        return aiConversationLock.execute(
                userId,
                conversationId,
                () -> doChat(userId, request)
        );
    }

    private AgentChatVO doChat(
            Long userId,
            SubmitAdvisorRequest request
    ) {
        // 组装agent接口请求参数
        AiAdvisorRequest aiAdvisorRequest = new AiAdvisorRequest();
        aiAdvisorRequest.setUserId(userId);

        // 校验conversation是否存在
        SmsAiConversation smsAiConversation = smsAiConversationService.requireOwnedConversation(userId, request.getConversationId().toString());
        String conversationId = smsAiConversation.getConversationId();

        aiAdvisorRequest.setConversationId(UUID.fromString(conversationId));
        aiAdvisorRequest.setMessage(request.getMessage());
        AnswerOverviewVO overview = aiAnswerService.getAnswerOverview(userId);
        KnowledgeAnalysisVO knowledgeAnalysis = aiAnswerService.getKnowledgeAnalysis(userId);
        aiAdvisorRequest.setOverview(overview);
        aiAdvisorRequest.setKnowledgeAnalysis(knowledgeAnalysis);

        // 调用接口前先额度校验，额度不够直接退出
        aiRequestGuard.acquire(userId, AiAction.ADVISOR);
        // 保存会话中用户消息
        String turnId = UUID.randomUUID().toString();
        aiConversationMessageWriter.saveUserMessage(userId, conversationId, turnId, request.getMessage());
        // 调用agent聊天接口，判断是否需要携带历史聊天记录
        AiAdvisorResponse response = invokeAdvisorWithRecovery(aiAdvisorRequest, userId, conversationId, turnId);

        if (response == null || response.getAnswer() == null ||
                !aiAdvisorRequest.getConversationId().equals(response.getConversationId())) {

            throw new IllegalStateException(
                    "AI学习顾问响应不合法"
            );
        }

        // 8. 保存会话中AI回复和生成的题目，返回生成题目
        AgentChatVO agentChatVO = aiConversationMessageWriter.saveAssistantMessageAndPractices(
                userId,
                conversationId,
                turnId,
                response
        );
        return agentChatVO;
    }

    private boolean isHistoryRequired(FeignException exception) {
        // 必须是HTTP 409
        if (exception.status() != 409) {
            return false;
        }

        String responseBody = exception.contentUTF8();

        if (responseBody == null || responseBody.isBlank()) {
            return false;
        }

        try {
            JsonNode root =
                    objectMapper.readTree(responseBody);

            String code = root
                    .path("detail")
                    .path("code")
                    .asText();

            return "HISTORY_REQUIRED".equals(code);

        } catch (JsonProcessingException e) {

            return false;
        }
    }

    private AiAdvisorResponse invokeAdvisorWithRecovery(
            AiAdvisorRequest aiRequest, Long userId, String conversationId, String turnId) {

        try {
            // 第一次调用Python
            return aiAdvisorFeignClient.chat(aiRequest);
        } catch (FeignException e) {
            // 其他异常继续抛给原来的异常处理器
            if (!isHistoryRequired(e)) {

                throw e;
            }

            log.info(
                    "Redis Checkpoint未命中，开始恢复历史消息，conversationId={}",
                    conversationId
            );

            // 从MySQL查询历史记录
            List<AiAdvisorHistoryMessage> history =
                    aiAdvisorHistoryLoader.loadHistory(userId, conversationId, turnId);

            // 即使没有历史消息，也必须设置空列表
            aiRequest.setHistoryMessages(history);
            log.info(
                    "历史消息加载完成，准备第二次调用AI服务，conversationId={}，historySize={}",
                    conversationId,
                    history.size()
            );
            // 第二次调用Python
            return aiAdvisorFeignClient.chat(aiRequest);
        }
    }
}
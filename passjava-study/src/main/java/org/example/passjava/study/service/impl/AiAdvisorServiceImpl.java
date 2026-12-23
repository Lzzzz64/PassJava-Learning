package org.example.passjava.study.service.impl;

import org.example.passjava.study.component.AiRequestGuard;
import org.example.passjava.study.dto.AiAdvisorRequest;
import org.example.passjava.study.dto.AiAdvisorResponse;
import org.example.passjava.study.dto.AiPracticeResponse;
import org.example.passjava.study.dto.SubmitAdvisorRequest;
import org.example.passjava.study.enums.AiAction;
import org.example.passjava.study.feign.AiAdvisorFeignClient;
import org.example.passjava.study.service.AiAdvisorService;
import org.example.passjava.study.service.AiAnswerService;
import org.example.passjava.study.service.SmsAiDailyUsageService;
import org.example.passjava.study.service.SmsGeneratedQuestionService;
import org.example.passjava.study.vo.AgentChatVO;
import org.example.passjava.study.vo.AnswerOverviewVO;
import org.example.passjava.study.vo.GeneratedQuestionVO;
import org.example.passjava.study.vo.KnowledgeAnalysisVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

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
    /**
     * 和agent聊天
     * @param request
     * @param userId
     * @return
     */
    @Override
    public AgentChatVO chat(SubmitAdvisorRequest request, Long userId) {
        // 组装agent接口请求参数
        AiAdvisorRequest aiAdvisorRequest = new AiAdvisorRequest();
        aiAdvisorRequest.setUserId(userId);
        UUID conversationId = request.getConversationId();
        if(conversationId == null) {
            conversationId = UUID.randomUUID();
        }
        aiAdvisorRequest.setConversationId(conversationId);
        aiAdvisorRequest.setMessage(request.getMessage());
        AnswerOverviewVO overview = aiAnswerService.getAnswerOverview(userId);
        KnowledgeAnalysisVO knowledgeAnalysis = aiAnswerService.getKnowledgeAnalysis(userId);
        aiAdvisorRequest.setOverview(overview);
        aiAdvisorRequest.setKnowledgeAnalysis(knowledgeAnalysis);

        // 调用agent聊天接口
        // 调用接口前先额度校验，额度不够直接退出
        aiRequestGuard.acquire(userId, AiAction.ADVISOR);
        AiAdvisorResponse response = aiAdvisorFeignClient.chat(aiAdvisorRequest);

        if (response == null
                || response.getAnswer() == null
                || !conversationId.equals(
                response.getConversationId()
        )) {

            throw new IllegalStateException(
                    "AI学习顾问响应不合法"
            );
        }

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
                List<GeneratedQuestionVO> generatedQuestionVOS = smsGeneratedQuestionServiceImpl.savePracticeQuestion(
                        practice, userId
                );

                generatedQuestionVOList.addAll(generatedQuestionVOS);
            }
        }

        // 构建agent返回给前端的数据
        AgentChatVO agentChatVO = new AgentChatVO();
        agentChatVO.setConversationId(aiAdvisorRequest.getConversationId());
        agentChatVO.setAnswer(response.getAnswer());
        agentChatVO.setToolsUsed(response.getToolsUsed());
        agentChatVO.setQuestions(generatedQuestionVOList);
        return agentChatVO;
    }
}

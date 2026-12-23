package org.example.passjava.study.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.passjava.study.common.Result;
import org.example.passjava.study.component.AiRequestGuard;
import org.example.passjava.study.dto.*;
import org.example.passjava.study.entity.SmsAnswerRecord;
import org.example.passjava.study.enums.AiAction;
import org.example.passjava.study.feign.AiProfileFeignClient;
import org.example.passjava.study.feign.AiScoreFeignClient;
import org.example.passjava.study.feign.QuestionFeignClient;
import org.example.passjava.study.mapper.SmsAnswerRecordMapper;
import org.example.passjava.study.service.AiAnswerService;
import org.example.passjava.study.service.AiProfileService;
import org.example.passjava.study.service.SmsAiDailyUsageService;
import org.example.passjava.study.vo.AnswerOverviewVO;
import org.example.passjava.study.vo.KnowledgeAnalysisVO;
import org.example.passjava.study.vo.KnowledgePointVO;
import org.example.passjava.study.vo.QmsQuestionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class AiProfileServiceImpl implements AiProfileService {
    @Autowired
    private SmsAiDailyUsageService smsAiDailyUsageService;
    @Autowired
    private AiAnswerService aiAnswerService;
    @Autowired
    private AiProfileFeignClient aiProfileFeignClient;
    @Autowired
    private AiRequestGuard aiRequestGuard;

    /**
     * 分析用户知识画像
     * @param userId
     * @return
     */
    @Override
    public AiProfileResponse analyze(Long userId) {
        // 1. 获取用户答题概况
        AnswerOverviewVO answerOverviewVO = aiAnswerService.getAnswerOverview(userId);
        if(answerOverviewVO.getTotalAnswers() == 0){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "当前用户暂无答题记录，无法生成知识画像"
            );
        }

        // 2. 获取用户薄弱知识点统计
        KnowledgeAnalysisVO knowledgeAnalysisVO = aiAnswerService.getKnowledgeAnalysis(userId);

        // 3. 组装 AI 请求
        AiProfileRequest aiProfileRequest = new AiProfileRequest();

        AiProfileRequest.AnswerOverview answerOverview = new AiProfileRequest.AnswerOverview();
        answerOverview.setTotalAnswers(answerOverviewVO.getTotalAnswers());
        answerOverview.setAverageScore(answerOverviewVO.getAverageScore());
        answerOverview.setHighestScore(answerOverviewVO.getHighestScore());
        answerOverview.setLowestScore(answerOverviewVO.getLowestScore());
        answerOverview.setCorrectnessRate(answerOverviewVO.getCorrectnessRate());
        answerOverview.setCompletenessRate(answerOverviewVO.getCompletenessRate());
        answerOverview.setLogicRate(answerOverviewVO.getLogicRate());
        answerOverview.setExpressionRate(answerOverviewVO.getExpressionRate());

        AiProfileRequest.KnowledgeAnalysis knowledgeAnalysis = new AiProfileRequest.KnowledgeAnalysis();
        knowledgeAnalysis.setTotalKnowledgePoints(knowledgeAnalysisVO.getTotalKnowledgePoints());
        List<AiProfileRequest.KnowledgePoint> knowledgePoints = new ArrayList<>();
        for(KnowledgePointVO knowledgePointVO : knowledgeAnalysisVO.getKnowledgePoints()){
            AiProfileRequest.KnowledgePoint knowledgePoint = new AiProfileRequest.KnowledgePoint();
            knowledgePoint.setKnowledge(knowledgePointVO.getKnowledge());
            knowledgePoint.setOccurrenceCount(knowledgePointVO.getOccurrenceCount());
            knowledgePoint.setQuestionCount(knowledgePointVO.getQuestionCount());
            knowledgePoint.setLastOccurrenceTime(knowledgePointVO.getLastOccurrenceTime());
            knowledgePoints.add(knowledgePoint);
        }
        knowledgeAnalysis.setKnowledgePoints(knowledgePoints);

        aiProfileRequest.setOverview(answerOverview);
        aiProfileRequest.setKnowledgeAnalysis(knowledgeAnalysis);

        // 4. 调用 Python AI Service
        // 调用接口前先额度校验，额度不够直接退出
        aiRequestGuard.acquire(userId, AiAction.ADVISOR);
        AiProfileResponse aiProfileResponse = aiProfileFeignClient.analyze(aiProfileRequest);
        return aiProfileResponse;
    }
}

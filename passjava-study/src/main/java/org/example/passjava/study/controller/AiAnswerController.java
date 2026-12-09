package org.example.passjava.study.controller;

import jakarta.validation.Valid;
import org.example.passjava.study.common.Result;
import org.example.passjava.study.dto.AiScoreHistoryRequest;
import org.example.passjava.study.dto.AiScoreResponse;
import org.example.passjava.study.dto.SubmitAnswerRequest;
import org.example.passjava.study.entity.SmsAnswerRecord;
import org.example.passjava.study.service.AiAnswerService;
import org.example.passjava.study.vo.AnswerOverviewVO;
import org.example.passjava.study.vo.KnowledgeAnalysisVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/study/ai")
public class AiAnswerController {
    @Autowired
    private AiAnswerService aiAnswerService;

    /**
     * 获取当前用户id
     * @param jwt
     * @return
     */
    private Long currentUserId(Jwt jwt) {
        try {
            return Long.valueOf(jwt.getSubject());
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "无效用户身份");
        }
    }

    /**
     * 对用户回答进行ai分析
     * @param jwt
     * @param submitAnswerRequest
     * @return
     */
    @PostMapping("/score")
    public Result<AiScoreResponse> answerEvaluation(@AuthenticationPrincipal Jwt jwt,
                                            @Valid @RequestBody SubmitAnswerRequest submitAnswerRequest) {
        Long userId = currentUserId(jwt);
        AiScoreResponse aiScoreResponse = aiAnswerService.answerEvaluation(userId, submitAnswerRequest);
        return Result.success(aiScoreResponse, "AI 分析完成");
    }

    /**
     * 获取答题历史记录
     * @param jwt
     * @param request
     * @return
     */
    @PostMapping("/history")
    public Result<List<SmsAnswerRecord>> getAnswerRecordById(@AuthenticationPrincipal Jwt jwt,
                                                             @RequestBody AiScoreHistoryRequest request) {
        Long userId = currentUserId(jwt);
        List<SmsAnswerRecord> answerRecordById = aiAnswerService.getAnswerRecordById(userId, request);
        return Result.success(answerRecordById, "获取 答题历史记录 成功");
    }

    /**
     * 获取用户答题概况
     * @param jwt
     * @return
     */
    @GetMapping("/overview")
    public Result<AnswerOverviewVO> getAnswerOverview(@AuthenticationPrincipal Jwt jwt) {
        Long userId = currentUserId(jwt);
        AnswerOverviewVO answerOverview = aiAnswerService.getAnswerOverview(userId);
        return Result.success(answerOverview, "获取 用户答题概况 成功");
    }

    /**
     * 获取用户遗漏知识点统计
     * @param jwt
     * @return
     */
    @GetMapping("/knowledge")
    public Result<KnowledgeAnalysisVO> getKnowledgeAnalysis(@AuthenticationPrincipal Jwt jwt) {
        Long userId = currentUserId(jwt);
        KnowledgeAnalysisVO knowledgeAnalysis = aiAnswerService.getKnowledgeAnalysis(userId);
        return Result.success(knowledgeAnalysis, "获取 用户遗漏知识点统计 成功");
    }
}

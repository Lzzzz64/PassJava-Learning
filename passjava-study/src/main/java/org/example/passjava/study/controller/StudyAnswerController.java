package org.example.passjava.study.controller;

import jakarta.validation.Valid;
import org.example.passjava.study.common.Result;
import org.example.passjava.study.dto.AiScoreResponse;
import org.example.passjava.study.dto.SubmitAnswerRequest;
import org.example.passjava.study.service.AiAnswerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/study/ai")
public class StudyAnswerController {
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
    @PostMapping
    public Result<AiScoreResponse> answerEvaluation(@AuthenticationPrincipal Jwt jwt,
                                            @Valid @RequestBody SubmitAnswerRequest submitAnswerRequest) {
        Long userId = currentUserId(jwt);
        AiScoreResponse aiScoreResponse = aiAnswerService.answerEvaluation(userId, submitAnswerRequest);
        return Result.success(aiScoreResponse, "AI 分析完成");
    }
}

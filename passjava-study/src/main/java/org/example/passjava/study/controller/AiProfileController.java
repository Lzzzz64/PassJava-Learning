package org.example.passjava.study.controller;

import jakarta.validation.Valid;
import org.example.passjava.study.common.Result;
import org.example.passjava.study.dto.AiProfileResponse;
import org.example.passjava.study.dto.AiScoreResponse;
import org.example.passjava.study.dto.SubmitAnswerRequest;
import org.example.passjava.study.service.AiAnswerService;
import org.example.passjava.study.service.AiProfileService;
import org.example.passjava.study.vo.AnswerOverviewVO;
import org.example.passjava.study.vo.KnowledgeAnalysisVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/study/ai")
public class AiProfileController {
    @Autowired
    private AiProfileService aiProfileService;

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
     * 分析用户知识画像
     * @param jwt
     * @return
     */
    @GetMapping("/profile")
    public Result<AiProfileResponse> analysisProfile(@AuthenticationPrincipal Jwt jwt) {
        Long userId = currentUserId(jwt);
        AiProfileResponse analyze = aiProfileService.analyze(userId);
        return Result.success(analyze, "分析 用户知识画像 成功");
    }
}

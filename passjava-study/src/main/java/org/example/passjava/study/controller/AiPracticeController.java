package org.example.passjava.study.controller;

import org.example.passjava.study.common.Result;
import org.example.passjava.study.dto.SubmitPracticeRequest;
import org.example.passjava.study.entity.SmsGeneratedQuestion;
import org.example.passjava.study.service.SmsGeneratedQuestionService;
import org.example.passjava.study.vo.GeneratedQuestionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/study/ai")
public class AiPracticeController {
    @Autowired
    private SmsGeneratedQuestionService smsGeneratedQuestionService;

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
     * 生成AI个性化专项练习题
     * @param jwt
     * @param request
     * @return
     */
    @PostMapping("/practice")
    public Result<List<GeneratedQuestionVO>> generatePractice(@AuthenticationPrincipal Jwt jwt,
                                                             @RequestBody SubmitPracticeRequest request) {
        Long userId = currentUserId(jwt);
        List<GeneratedQuestionVO> generatedQuestionVOS = smsGeneratedQuestionService.generatePractice(userId, request);
        return Result.success(generatedQuestionVOS, "生成 AI个性化专项练习题 成功");
    }

    /**
     * 获取全部AI个性化专项练习题
     * @param jwt
     * @return
     */
    @GetMapping("/practice")
    public Result<List<SmsGeneratedQuestion>> getPracticeQuestionList(@AuthenticationPrincipal Jwt jwt){
        Long userId = currentUserId(jwt);
        List<SmsGeneratedQuestion> practiceQuestionsList = smsGeneratedQuestionService.getPracticeQuestionList(userId);
        return Result.success(practiceQuestionsList, "获取 全部AI个性化专项练习题 成功");
    }

    /**
     * 根据题目Id获取AI个性化专项练习题
     * @param jwt
     * @return
     */
    @GetMapping("/practice/{id}")
    public Result<SmsGeneratedQuestion> getPracticeQuestionById(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id){
        Long userId = currentUserId(jwt);
        SmsGeneratedQuestion practiceQuestion = smsGeneratedQuestionService.getPracticeQuestionByUserId(userId, id);
        return Result.success(practiceQuestion, "根据题目Id获取 AI个性化专项练习题 成功");
    }
}

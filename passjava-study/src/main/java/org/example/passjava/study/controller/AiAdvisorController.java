package org.example.passjava.study.controller;

import org.example.passjava.study.common.Result;
import org.example.passjava.study.dto.SubmitAdvisorRequest;
import org.example.passjava.study.service.AiAdvisorService;
import org.example.passjava.study.vo.AgentChatVO;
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
@RequestMapping("/study/advisor")
public class AiAdvisorController {
    @Autowired
    private AiAdvisorService aiAdvisorService;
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
     * 与agent聊天
     * @param request
     * @param jwt
     * @return
     */
    @PostMapping
    public Result<AgentChatVO> Chat(@RequestBody SubmitAdvisorRequest request, @AuthenticationPrincipal Jwt jwt) {
        Long userId = currentUserId(jwt);
        AgentChatVO chat = aiAdvisorService.chat(request, userId);
        return Result.success(chat, "返回 学习顾问智能体回复 成功");
    }
}

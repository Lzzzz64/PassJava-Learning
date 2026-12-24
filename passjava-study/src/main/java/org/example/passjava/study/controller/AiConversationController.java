package org.example.passjava.study.controller;

import jakarta.validation.Valid;
import org.example.passjava.study.common.Result;
import org.example.passjava.study.dto.SubmitConversationTitleRequest;
import org.example.passjava.study.dto.SubmitMessagePageRequest;
import org.example.passjava.study.dto.SubmitPageRequest;
import org.example.passjava.study.service.SmsAiConversationService;
import org.example.passjava.study.vo.AiConversationVO;
import org.example.passjava.study.vo.AiMessageVO;
import org.example.passjava.study.vo.PageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/study/ai/conversation")
public class AiConversationController {
    @Autowired
    private SmsAiConversationService smsAiConversationService;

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
     * 创建新会话
     * @param jwt
     * @return
     */
    @PostMapping
    public Result<AiConversationVO> createConversation(@AuthenticationPrincipal Jwt jwt) {
        Long userId = currentUserId(jwt);
        AiConversationVO conversation = smsAiConversationService.createConversation(userId);
        return Result.success(conversation, "创建新会话成功");
    }

    /**
     * 分页查询用户会话记录
     * @param request
     * @param jwt
     * @return
     */
    @GetMapping("/conversation")
    public Result<PageVO<AiConversationVO>> getConversationPage(
            @Valid @RequestBody SubmitPageRequest request,
            @AuthenticationPrincipal Jwt jwt){
        Long userId = currentUserId(jwt);
        PageVO<AiConversationVO> conversationPage = smsAiConversationService.getConversationPage(request, userId);
        return Result.success(conversationPage, "分页查询用户会话记录成功");
    }

    /**
     * 分页查询用户某个会话中消息记录
     * @param request
     * @param jwt
     * @return
     */
    @GetMapping("/message")
    public Result<PageVO<AiMessageVO>> getMessagePage(
            @Valid @RequestBody SubmitMessagePageRequest request,
            @AuthenticationPrincipal Jwt jwt){
        Long userId = currentUserId(jwt);
        PageVO<AiMessageVO> messagePage = smsAiConversationService.getMessagePage(request, userId);
        return Result.success(messagePage, "分页查询用户会话中消息记录成功");
    }

    /**
     * 更新会话标题
     * @param request
     * @param jwt
     * @return
     */
    @PutMapping
    public Result updateConversationTitle(
            @Valid @RequestBody SubmitConversationTitleRequest request,
            @AuthenticationPrincipal Jwt jwt){
        Long userId = currentUserId(jwt);
        smsAiConversationService.updateConversationTitle(request, userId);
        return Result.success(null, "更新会话标题成功");
    }

    /**
     * 删除会话
     * @param jwt
     * @param conversationId
     * @return
     */
    @DeleteMapping("/{conversationId}")
    public Result deleteConversation(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID conversationId){
        Long userId = currentUserId(jwt);
        smsAiConversationService.deleteConversation(userId, conversationId);
        return Result.success(null, "删除会话成功");
    }
}

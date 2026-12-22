package org.example.passjava.study.controller;

import org.example.passjava.study.common.Result;
import org.example.passjava.study.service.SmsAiDailyUsageService;
import org.example.passjava.study.vo.AiQuotaQueryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/study/ai/quota")
public class AiQuotaController {
    @Autowired
    private SmsAiDailyUsageService smsAiDailyUsageService;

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
     * 查询当前登录用户今日使用额度及上限
     * @param jwt
     * @return
     */
    @GetMapping("/today")
    public Result<AiQuotaQueryVO> getTodayQuota(@AuthenticationPrincipal Jwt jwt) {
        Long userId = currentUserId(jwt);
        AiQuotaQueryVO todayQuota = smsAiDailyUsageService.getTodayQuota(userId);
        return Result.success(todayQuota, "获取今日使用额度及上限成功");
    }
}

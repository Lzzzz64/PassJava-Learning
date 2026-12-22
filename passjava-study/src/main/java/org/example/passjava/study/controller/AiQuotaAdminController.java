package org.example.passjava.study.controller;

import com.nimbusds.jwt.JWT;
import jakarta.validation.Valid;
import org.example.passjava.study.common.Result;
import org.example.passjava.study.dto.SubmitQuotaPageRequest;
import org.example.passjava.study.dto.SubmitQuotaUpdateRequest;
import org.example.passjava.study.entity.SmsAiQuotaResetLog;
import org.example.passjava.study.service.AiQuotaAdminService;
import org.example.passjava.study.service.SmsAiQuotaResetLogService;
import org.example.passjava.study.vo.AiQuotaAdminUserVO;
import org.example.passjava.study.vo.AiQuotaResetVO;
import org.example.passjava.study.vo.PageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/study/ai/admin/quota")
public class AiQuotaAdminController {
    @Autowired
    private AiQuotaAdminService aiQuotaAdminService;
    @Autowired
    private SmsAiQuotaResetLogService smsAiQuotaResetLogService;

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
     * 分页查询用户AI使用额度及上限
     * @param request
     * @return
     */
    @GetMapping
    public Result<PageVO<AiQuotaAdminUserVO>> getQuotaPage(
            @Valid @RequestBody SubmitQuotaPageRequest request
    ) {
        PageVO<AiQuotaAdminUserVO> quotaPage = aiQuotaAdminService.getQuotaPage(request);
        return Result.success(quotaPage, "分页查询用户AI额度成功");
    }

    /**
     * 查询指定用户AI使用额度及上限
     * @param userId
     * @param jwt
     * @return
     */
    @GetMapping("/{userId}")
    public Result<AiQuotaAdminUserVO> getUserQuota(@PathVariable Long userId,
                                                   @AuthenticationPrincipal Jwt jwt) {
        AiQuotaAdminUserVO userQuota = aiQuotaAdminService.getUserQuota(userId, jwt);
        return Result.success(userQuota, "根据userId查询用户AI额度成功");
    }

    /**
     * 修改指定用户AI额度上限
     * @param userId
     * @param request
     * @param jwt
     * @return
     */
    @PutMapping("/{userId}")
    public Result updateUserQuota(
            @PathVariable Long userId,
            @Valid @RequestBody SubmitQuotaUpdateRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        aiQuotaAdminService.updateUserQuota(userId, request, jwt);
        return Result.success(null, "修改用户AI额度上限成功");
    }

    /**
     * 重置指定用户今日AI使用额度
     * @param jwt
     * @param userId
     * @return
     */
    @PostMapping("/reset/{userId}")
    public Result<AiQuotaResetVO> resetUserQuota(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long userId
    ) {
        Long adminId = currentUserId(jwt);
        AiQuotaResetVO aiQuotaResetVO = aiQuotaAdminService.resetUserQuota(adminId, userId, jwt);
        return Result.success(aiQuotaResetVO, "重置指定用户AI使用额度成功");
    }

    /**
     * 重置所有用户今日AI使用额度
     * @param jwt
     * @return
     */
    @PostMapping("/reset")
    public Result<AiQuotaResetVO> resetAllQuota(@AuthenticationPrincipal Jwt jwt) {
        Long adminId = currentUserId(jwt);
        AiQuotaResetVO aiQuotaResetVO = aiQuotaAdminService.resetAllQuota(adminId);
        return Result.success(aiQuotaResetVO, "重置所有用户AI使用额度成功");
    }

    /**
     * 获取所有重置记录
     * @return
     */
    @GetMapping("/reset")
    public Result<List<SmsAiQuotaResetLog>> getResetLog() {
        List<SmsAiQuotaResetLog> list = smsAiQuotaResetLogService.list();
        return Result.success(list, "获取所有重置记录");
    }
}

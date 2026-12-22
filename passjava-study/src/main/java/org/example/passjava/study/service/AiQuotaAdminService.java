package org.example.passjava.study.service;

import org.example.passjava.study.dto.SubmitQuotaPageRequest;
import org.example.passjava.study.dto.SubmitQuotaUpdateRequest;
import org.example.passjava.study.vo.AiQuotaAdminUserVO;
import org.example.passjava.study.vo.AiQuotaResetVO;
import org.example.passjava.study.vo.PageVO;
import org.springframework.security.oauth2.jwt.Jwt;

public interface AiQuotaAdminService {
    /**
     * 分页查询用户AI额度
     */
    PageVO<AiQuotaAdminUserVO> getQuotaPage(
            SubmitQuotaPageRequest request
    );

    /**
     * 查询指定用户额度
     */
    AiQuotaAdminUserVO getUserQuota(
            Long userId,
            Jwt jwt
    );

    /**
     * 修改指定用户额度上限
     */
    void updateUserQuota(
            Long userId,
            SubmitQuotaUpdateRequest request,
            Jwt jwt
    );

    /**
     * 重置指定用户今日AI使用额度
     */
    AiQuotaResetVO resetUserQuota(
            Long adminId,
            Long userId,
            Jwt jwt
    );

    /**
     * 重置全部用户今日AI使用额度
     */
    AiQuotaResetVO resetAllQuota(
            Long adminId
    );
}

package org.example.passjava.study.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.example.passjava.study.common.Result;
import org.example.passjava.study.component.AiQuotaResetExecutor;
import org.example.passjava.study.component.AiQuotaViewConverter;
import org.example.passjava.study.dto.SubmitQuotaPageRequest;
import org.example.passjava.study.dto.SubmitQuotaUpdateRequest;
import org.example.passjava.study.entity.AiQuotaSnapshot;
import org.example.passjava.study.entity.SmsAiQuotaResetLog;
import org.example.passjava.study.feign.MemberQuotaFeignClient;
import org.example.passjava.study.mapper.SmsAiDailyUsageMapper;
import org.example.passjava.study.mapper.SmsAiQuotaResetLogMapper;
import org.example.passjava.study.mapper.SmsAiUserQuotaMapper;
import org.example.passjava.study.service.AiQuotaAdminService;
import org.example.passjava.study.service.SmsAiDailyUsageService;
import org.example.passjava.study.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Date;

@Slf4j
@Service
public class AiQuotaAdminServiceImpl implements AiQuotaAdminService {
    @Autowired
    private SmsAiDailyUsageService smsAiDailyUsageService;
    @Autowired
    private SmsAiUserQuotaMapper smsAiUserQuotaMapper;
    @Autowired
    private SmsAiDailyUsageMapper smsAiDailyUsageMapper;
    @Autowired
    private SmsAiQuotaResetLogMapper smsAiQuotaResetLogMapper;
    @Autowired
    private MemberQuotaFeignClient memberQuotaFeignClient;
    @Autowired
    @Qualifier("aiQuotaClock")
    private Clock aiQuotaClock;
    @Autowired
    private AiQuotaResetExecutor aiQuotaResetExecutor;


    @Override
    @Transactional(readOnly = true)
    public PageVO<AiQuotaAdminUserVO> getQuotaPage(
            SubmitQuotaPageRequest request
    ) {
        LocalDate today = LocalDate.now(aiQuotaClock);

        // 1. 创建分页对象
        IPage<AiQuotaSnapshot> page = new Page<>(
                request.getPage(),
                request.getSize()
        );

        // 2. 分页查询用户额度
        IPage<AiQuotaSnapshot> result =
                smsAiDailyUsageMapper.selectQuotaPage(page, today);

        // 3. 转换为 VO
        IPage<AiQuotaAdminUserVO> voPage =
                result.convert(snapshot -> new AiQuotaAdminUserVO(
                        snapshot.getUserId(),
                        today,
                        AiQuotaViewConverter.toItems(snapshot)
                ));

        // 4. 封装统一分页响应
        return PageVO.of(voPage);
    }

    @Override
    public AiQuotaAdminUserVO getUserQuota(Long userId, Jwt jwt) {
        checkUserExists(userId, jwt);
        AiQuotaQueryVO todayQuota = smsAiDailyUsageService.getTodayQuota(userId);
        AiQuotaAdminUserVO aiQuotaAdminUserVO = new AiQuotaAdminUserVO(
                userId,
                todayQuota.getUsageDate(),
                todayQuota.getQuotas()
        );
        return aiQuotaAdminUserVO;
    }

    @Override
    public void updateUserQuota(Long userId, SubmitQuotaUpdateRequest request, Jwt jwt) {
        checkUserExists(userId, jwt);
        smsAiUserQuotaMapper.upsertUserQuota(userId, request);
    }

    private void checkUserExists(Long userId, Jwt jwt) {

        if (userId == null || userId <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "用户ID不合法"
            );
        }

        Result<UmsUserVO> user;

        try {
            user = memberQuotaFeignClient.check(userId,
                    "Bearer " + jwt.getTokenValue());
        } catch (FeignException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "暂时无法验证用户信息",
                    e
            );
        }

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "用户服务响应异常"
            );
        }

        if (user.getData() == null || user.getData().getUserId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "指定用户不存在"
            );
        }
    }

    @Override
    public AiQuotaResetVO resetUserQuota(Long adminId, Long userId, Jwt jwt) {
        checkUserExists(userId, jwt);
        return aiQuotaResetExecutor.resetUserQuota(adminId, userId);
    }

    @Override
    public AiQuotaResetVO resetAllQuota(Long adminId) {
        return aiQuotaResetExecutor.resetAllQuota(adminId);
    }
}

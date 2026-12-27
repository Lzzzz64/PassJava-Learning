package org.example.passjava.study.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.passjava.study.component.AiConversationLock;
import org.example.passjava.study.dto.SubmitConversationTitleRequest;
import org.example.passjava.study.dto.SubmitMessagePageRequest;
import org.example.passjava.study.dto.SubmitPageRequest;
import org.example.passjava.study.entity.SmsAiConversation;
import org.example.passjava.study.entity.SmsAiMessage;
import org.example.passjava.study.mapper.SmsAiMessageMapper;
import org.example.passjava.study.service.SmsAiConversationService;
import org.example.passjava.study.mapper.SmsAiConversationMapper;
import org.example.passjava.study.vo.AiConversationVO;
import org.example.passjava.study.vo.AiMessageVO;
import org.example.passjava.study.vo.PageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.UUID;

/**
* @author 123456
* @description 针对表【sms_ai_conversation(用户AI会话表)】的数据库操作Service实现
* @createDate 2026-12-24 10:45:27
*/
@Service
public class SmsAiConversationServiceImpl extends ServiceImpl<SmsAiConversationMapper, SmsAiConversation>
    implements SmsAiConversationService{
    @Autowired
    private SmsAiConversationMapper smsAiConversationMapper;
    @Autowired
    private SmsAiMessageMapper smsAiMessageMapper;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private AiConversationLock aiConversationLock;

    @Override
    public AiConversationVO createConversation(Long userId) {
        Date now = new Date();
        SmsAiConversation smsAiConversation = new SmsAiConversation();
        smsAiConversation.setConversationId(UUID.randomUUID().toString());
        smsAiConversation.setUserId(userId);
        smsAiConversation.setTitle("新会话");
        smsAiConversation.setLastMessageTime(now);
        smsAiConversation.setDeleted(0);
        smsAiConversation.setCreateTime(now);
        smsAiConversation.setUpdateTime(now);
        smsAiConversation.setMemoryCleanupStatus(0);
        smsAiConversation.setMemoryCleanupRetryCount(0);
        smsAiConversationMapper.insert(smsAiConversation);

        AiConversationVO aiConversationVO = new AiConversationVO();
        aiConversationVO.setUserId(userId);
        aiConversationVO.setConversationId(UUID.fromString(smsAiConversation.getConversationId()));
        aiConversationVO.setTitle(smsAiConversation.getTitle());
        aiConversationVO.setLastMessageTime(smsAiConversation.getLastMessageTime());

        return aiConversationVO;
    }

    @Override
    public SmsAiConversation requireOwnedConversation(Long userId, String conversationId) {
        SmsAiConversation smsAiConversation = smsAiConversationMapper.selectOne(
                new LambdaQueryWrapper<SmsAiConversation>()
                        .eq(SmsAiConversation::getUserId, userId)
                        .eq(SmsAiConversation::getConversationId, conversationId)
        );
        if (smsAiConversation == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "会话不存在"
            );
        }
        return smsAiConversation;
    }

    @Override
    public PageVO<AiConversationVO> getConversationPage(SubmitPageRequest request, Long userId) {
        // 1. 创建分页对象
        IPage<SmsAiConversation> page = new Page<>(
                request.getPage(),
                request.getSize()
        );

        // 2. 分页查询用户会话记录
        IPage<SmsAiConversation> result =
                smsAiConversationMapper.selectPage(
                        page,
                        new LambdaQueryWrapper<SmsAiConversation>()
                                .eq(SmsAiConversation::getUserId, userId)
                                .eq(SmsAiConversation::getDeleted, 0)
                                .orderByDesc(SmsAiConversation::getLastMessageTime)
                );

        // 3. 转换为 VO
        IPage<AiConversationVO> voPage =
                result.convert(conversation -> {
                    AiConversationVO vo = new AiConversationVO();
                    vo.setConversationId(UUID.fromString(conversation.getConversationId()));
                    vo.setUserId(conversation.getUserId());
                    vo.setTitle(conversation.getTitle());
                    vo.setLastMessageTime(conversation.getLastMessageTime());
                    return vo;
                });

        // 4. 封装统一分页响应
        return PageVO.of(voPage);
    }

    @Override
    public void updateConversationTitle(SubmitConversationTitleRequest request, Long userId) {
        int rows = smsAiConversationMapper.update(
                null,
                new LambdaUpdateWrapper<SmsAiConversation>()
                        .eq(SmsAiConversation::getUserId, userId)
                        .eq(SmsAiConversation::getConversationId,
                                request.getConversationId().toString())
                        .set(SmsAiConversation::getTitle, request.getTitle())
                        .set(SmsAiConversation::getUpdateTime, new Date())
        );

        if (rows == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "会话不存在或未更新"
            );
        }
    }

    @Override
    public PageVO<AiMessageVO> getMessagePage(SubmitMessagePageRequest request, Long userId) {
        // 校验会话
        requireOwnedConversation(userId, request.getConversationId().toString());

        // 1. 创建分页对象
        IPage<SmsAiMessage> page = new Page<>(
                request.getPage(),
                request.getSize()
        );

        // 2. 分页查询用户会话记录
        IPage<SmsAiMessage> result =
                smsAiMessageMapper.selectPage(
                        page,
                        new LambdaQueryWrapper<SmsAiMessage>()
                                .eq(SmsAiMessage::getConversationId,
                                        request.getConversationId().toString())
                                .orderByDesc(SmsAiMessage::getId)
                );

        // 3. 转换为 VO
        IPage<AiMessageVO> voPage = result.convert(this::convertMessageToVO);

        // 4. 封装统一分页响应
        return PageVO.of(voPage);
    }

    @Override
    public void deleteConversation(Long userId, UUID conversationId) {
        SmsAiConversation conversation =
                requireOwnedConversation(userId, conversationId.toString());

        aiConversationLock.execute(
                userId,
                conversation.getConversationId(),
                () -> {
                    // 再次验证会话是否存在
                    requireOwnedConversation(userId, conversation.getConversationId());

                    int rows = smsAiConversationMapper.deleteAndScheduleCleanup(userId,
                            conversationId.toString());

                    if (rows == 0) {

                        throw new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "会话不存在"
                        );
                    }

                    return null;
                }
        );
    }

    private AiMessageVO convertMessageToVO(SmsAiMessage message) {
        AiMessageVO vo = new AiMessageVO();
        vo.setId(message.getId());
        vo.setConversationId(message.getConversationId());
        vo.setTurnId(message.getTurnId());
        vo.setRole(message.getRole());
        vo.setContent(message.getContent());
        vo.setCreateTime(message.getCreateTime());
        // 解析JSON字符串
        if (message.getPayload() != null) {
            try {
                vo.setPayload(
                        objectMapper.readTree(message.getPayload())
                );

            } catch (JsonProcessingException e) {
                throw new IllegalStateException(
                        "聊天记录解析失败",
                        e
                );
            }
        }

        return vo;
    }
}





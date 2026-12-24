package org.example.passjava.study.service;

import org.example.passjava.study.dto.SubmitConversationTitleRequest;
import org.example.passjava.study.dto.SubmitMessagePageRequest;
import org.example.passjava.study.dto.SubmitPageRequest;
import org.example.passjava.study.entity.SmsAiConversation;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.passjava.study.vo.AiConversationVO;
import org.example.passjava.study.vo.AiMessageVO;
import org.example.passjava.study.vo.PageVO;

import java.util.UUID;

/**
* @author 123456
* @description 针对表【sms_ai_conversation(用户AI会话表)】的数据库操作Service
* @createDate 2026-12-24 10:45:27
*/
public interface SmsAiConversationService extends IService<SmsAiConversation> {
    /**
     * 创建会话
     */
    AiConversationVO createConversation(Long userId);

    /**
     * 查询并校验会话归属
     */
    SmsAiConversation requireOwnedConversation(
            Long userId,
            String conversationId
    );

    /**
     * 分页查询会话记录
     */
    PageVO<AiConversationVO> getConversationPage(SubmitPageRequest request, Long userId);

    /**
     * 分页获取聊天记录
     */
    PageVO<AiMessageVO> getMessagePage(SubmitMessagePageRequest request, Long userId);

    /**
     * 更新会话标题
     */
    void updateConversationTitle(SubmitConversationTitleRequest request, Long userId);

    /**
     * 逻辑删除会话记录
     */
    void deleteConversation(Long userId, UUID conversationId);
}

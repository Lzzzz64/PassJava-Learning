package org.example.passjava.study.component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.example.passjava.study.feign.AiConversationFeignClient;
import org.example.passjava.study.mapper.SmsAiConversationMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AiConversationMemoryCleaner {
    @Autowired
    private SmsAiConversationMapper smsAiConversationMapper;
    @Autowired
    private AiConversationFeignClient aiConversationFeignClient;
    @Autowired
    private AiConversationLock aiConversationLock;

    public void clean(Long userId, String conversationId) {
        aiConversationLock.execute(
                userId,
                conversationId,
                () -> {
                    // 1. 再次检查任务状态
                    int count =
                            smsAiConversationMapper
                                    .countDueMemoryCleanup(userId, conversationId, 10);

                    if (count == 0) {
                        return null;
                    }

                    try {
                        // 2. 调用Python删除Redis Checkpoint
                        aiConversationFeignClient.deleteMemory(userId, conversationId);
                    } catch (Exception e) {
                        // 3. 清理失败
                        smsAiConversationMapper.markMemoryCleanupFailure(userId, conversationId);

                        log.error(
                                "AI会话记忆清理失败，userId={}, conversationId={}",
                                userId,
                                conversationId,
                                e
                        );

                        return null;
                    }

                    // 4. 清理成功
                    smsAiConversationMapper.markMemoryCleanupSuccess(userId, conversationId);

                    log.info(
                            "AI会话记忆清理成功，userId={}, conversationId={}",
                            userId,
                            conversationId
                    );

                    return null;
                }
        );
    }
}
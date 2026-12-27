package org.example.passjava.study.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.example.passjava.study.component.AiConversationMemoryCleaner;
import org.example.passjava.study.entity.SmsAiConversation;
import org.example.passjava.study.mapper.SmsAiConversationMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class AiConversationMemoryCleanupJob {
    @Autowired
    private SmsAiConversationMapper smsAiConversationMapper;
    @Autowired
    private AiConversationMemoryCleaner aiConversationMemoryCleaner;

    @Scheduled(fixedDelay = 30000)
    public void cleanConversationMemory() {

        // 1. 每次最多查询20条
        List<SmsAiConversation> conversations =
                smsAiConversationMapper
                        .selectDueMemoryCleanup(20,10);

        // 2. 遍历执行清理
        for (SmsAiConversation conversation: conversations) {

            try {
                aiConversationMemoryCleaner.clean(
                        conversation.getUserId(), conversation.getConversationId());

            } catch (Exception e) {

                log.warn(
                        "AI会话清理任务执行异常，conversationId={}",
                        conversation.getConversationId(),
                        e
                );
            }
        }
    }
}
package org.example.passjava.study.vo;

import lombok.Data;

import java.util.Date;
import java.util.UUID;

@Data
public class AiConversationVO {
    private UUID conversationId;
    private Long userId;
    private String title;
    private Date lastMessageTime;
}

package org.example.passjava.study.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiAdvisorHistoryMessage {

    /**
     * 消息角色
     * USER / ASSISTANT
     */
    private String role;

    /**
     * 消息内容
     */
    private String content;
}
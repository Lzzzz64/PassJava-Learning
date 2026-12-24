package org.example.passjava.study.vo;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
public class AiMessageVO {
    private Long id;
    private String conversationId;
    private String turnId;
    private String role;
    private String content;
    private JsonNode payload;
    private Date createTime;
}
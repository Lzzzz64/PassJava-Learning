package org.example.passjava.study.service;

import org.example.passjava.study.dto.AiAdvisorRequest;
import org.example.passjava.study.dto.SubmitAdvisorRequest;
import org.example.passjava.study.vo.AgentChatVO;

public interface AiAdvisorService {
    AgentChatVO chat(SubmitAdvisorRequest request, Long userId);
}

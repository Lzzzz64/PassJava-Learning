package org.example.passjava.study.service;

import org.example.passjava.study.dto.AiProfileResponse;
import org.example.passjava.study.dto.AiScoreResponse;
import org.example.passjava.study.dto.SubmitAnswerRequest;
import org.example.passjava.study.vo.AnswerOverviewVO;
import org.example.passjava.study.vo.KnowledgeAnalysisVO;

public interface AiProfileService {
    AiProfileResponse analyze(Long userId);
}

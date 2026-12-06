package org.example.passjava.study.service;

import org.example.passjava.study.dto.AiScoreResponse;
import org.example.passjava.study.dto.SubmitAnswerRequest;
import org.example.passjava.study.vo.AnswerOverviewVO;
import org.example.passjava.study.vo.KnowledgeAnalysisVO;

public interface AiAnswerService {
    AiScoreResponse answerEvaluation(
            Long userId,
            SubmitAnswerRequest request
    );

    AnswerOverviewVO getAnswerOverview(Long userId);

    KnowledgeAnalysisVO getKnowledgeAnalysis(Long userId);
}

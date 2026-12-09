package org.example.passjava.study.service;

import org.example.passjava.study.dto.AiScoreHistoryRequest;
import org.example.passjava.study.dto.AiScoreResponse;
import org.example.passjava.study.dto.SubmitAnswerRequest;
import org.example.passjava.study.entity.SmsAnswerRecord;
import org.example.passjava.study.vo.AnswerOverviewVO;
import org.example.passjava.study.vo.KnowledgeAnalysisVO;

import java.util.List;

public interface AiAnswerService {
    AiScoreResponse answerEvaluation(
            Long userId,
            SubmitAnswerRequest request
    );

    List<SmsAnswerRecord> getAnswerRecordById(Long userId, AiScoreHistoryRequest request);

    AnswerOverviewVO getAnswerOverview(Long userId);

    KnowledgeAnalysisVO getKnowledgeAnalysis(Long userId);
}

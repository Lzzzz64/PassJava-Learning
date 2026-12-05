package org.example.passjava.study.service;

import org.example.passjava.study.dto.AiScoreResponse;
import org.example.passjava.study.dto.SubmitAnswerRequest;

public interface AiAnswerService {
    AiScoreResponse answerEvaluation(
            Long userId,
            SubmitAnswerRequest request
    );
}

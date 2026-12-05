package org.example.passjava.study.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.passjava.study.common.Result;
import org.example.passjava.study.dto.AiScoreRequest;
import org.example.passjava.study.dto.AiScoreResponse;
import org.example.passjava.study.dto.SubmitAnswerRequest;
import org.example.passjava.study.entity.SmsAnswerRecord;
import org.example.passjava.study.feign.AiScoreFeignClient;
import org.example.passjava.study.feign.QuestionFeignClient;
import org.example.passjava.study.mapper.SmsAnswerRecordMapper;
import org.example.passjava.study.service.AiAnswerService;
import org.example.passjava.study.vo.QmsQuestionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;

@Service
public class AiAnswerServiceImpl implements AiAnswerService {
    @Autowired
    private AiScoreFeignClient aiScoreFeignClient;
    @Autowired
    private QuestionFeignClient questionFeignClient;
    @Autowired
    private SmsAnswerRecordMapper smsAnswerRecordMapper;
    @Autowired
    private ObjectMapper objectMapper;
    /**
     * 对用户回答进行ai分析
     * @param userId
     * @param request
     * @return
     */
    @Override
    public AiScoreResponse answerEvaluation(Long userId, SubmitAnswerRequest request) {
        // 1. 调用 Question Service 获取题目
        Long questionId = request.getQuestionId();
        Result<QmsQuestionVO> questionById = questionFeignClient.getQuestionById(questionId);
        if(questionById == null || questionById.getData() == null || questionById.getData().getId() == null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "题库服务返回异常"
            );
        }
        QmsQuestionVO qmsQuestionVO = questionById.getData();

        // 2. 组装 AI 评分请求
        AiScoreRequest aiScoreRequest = new AiScoreRequest();
        aiScoreRequest.setQuestion(qmsQuestionVO.getTitle());
        aiScoreRequest.setReferenceAnswer(qmsQuestionVO.getAnswer());
        aiScoreRequest.setUserAnswer(request.getUserAnswer());

        // 3. 调用 Python AI Service
        AiScoreResponse aiScoreResponse = aiScoreFeignClient.evaluate(aiScoreRequest);
        if(aiScoreResponse == null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "ai回复服务返回异常"
            );
        }

        // 4. 后续在这里保存答题记录
        SmsAnswerRecord smsAnswerRecord = new SmsAnswerRecord();
        smsAnswerRecord.setUserId(userId);
        smsAnswerRecord.setUserAnswer(request.getUserAnswer());
        smsAnswerRecord.setQuestionId(qmsQuestionVO.getId());
        smsAnswerRecord.setTotalScore(aiScoreResponse.getTotalScore());
        smsAnswerRecord.setCorrectnessScore(aiScoreResponse.getCorrectness().getScore());
        smsAnswerRecord.setCompletenessScore(aiScoreResponse.getCompleteness().getScore());
        smsAnswerRecord.setLogicScore(aiScoreResponse.getLogic().getScore());
        smsAnswerRecord.setExpressionScore(aiScoreResponse.getExpression().getScore());
        try{
            smsAnswerRecord.setEvaluationResult(objectMapper.writeValueAsString(aiScoreResponse));
        }
        catch (JsonProcessingException e) {
            throw new RuntimeException("AI评分结果序列化失败", e);
        }
        Date date = new Date();
        smsAnswerRecord.setCreateTime(date);
        smsAnswerRecord.setUpdateTime(date);
        smsAnswerRecordMapper.insert(smsAnswerRecord);

        return aiScoreResponse;
    }
}

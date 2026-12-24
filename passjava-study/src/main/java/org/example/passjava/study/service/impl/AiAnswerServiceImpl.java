package org.example.passjava.study.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.passjava.study.common.Result;
import org.example.passjava.study.component.AiRequestGuard;
import org.example.passjava.study.dto.AiScoreHistoryRequest;
import org.example.passjava.study.dto.AiScoreRequest;
import org.example.passjava.study.dto.AiScoreResponse;
import org.example.passjava.study.dto.SubmitAnswerRequest;
import org.example.passjava.study.entity.SmsAnswerRecord;
import org.example.passjava.study.entity.SmsGeneratedQuestion;
import org.example.passjava.study.enums.AiAction;
import org.example.passjava.study.feign.AiScoreFeignClient;
import org.example.passjava.study.feign.QuestionFeignClient;
import org.example.passjava.study.mapper.SmsAnswerRecordMapper;
import org.example.passjava.study.service.AiAnswerService;
import org.example.passjava.study.service.SmsAiDailyUsageService;
import org.example.passjava.study.service.SmsGeneratedQuestionService;
import org.example.passjava.study.vo.AnswerOverviewVO;
import org.example.passjava.study.vo.KnowledgeAnalysisVO;
import org.example.passjava.study.vo.KnowledgePointVO;
import org.example.passjava.study.vo.QmsQuestionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.Map;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AiAnswerServiceImpl implements AiAnswerService {
    @Autowired
    private SmsAiDailyUsageService smsAiDailyUsageService;
    @Autowired
    private AiScoreFeignClient aiScoreFeignClient;
    @Autowired
    private QuestionFeignClient questionFeignClient;
    @Autowired
    private SmsAnswerRecordMapper smsAnswerRecordMapper;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private SmsGeneratedQuestionService smsGeneratedQuestionService;
    @Autowired
    private AiRequestGuard aiRequestGuard;
    /**
     * 对用户回答进行ai分析
     * @param userId
     * @param request
     * @return
     */
    @Override
    public AiScoreResponse answerEvaluation(Long userId, SubmitAnswerRequest request) {
        if(request.getQuestionSource().equals("BANK")){
            return bankAnswerEvaluation(userId, request);
        }else if (request.getQuestionSource().equals("AI")){
            return aiAnswerEvaluation(userId, request);
        }else {
            throw new IllegalArgumentException(
                    "不支持的题目来源"
            );
        }
    }

    /**
     * 对题库中的题目进行AI分析
     * @param userId
     * @param request
     * @return
     */
    private AiScoreResponse bankAnswerEvaluation(Long userId, SubmitAnswerRequest request) {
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
        // 调用接口前先额度校验，额度不够直接退出
        aiRequestGuard.acquire(userId, AiAction.SCORE);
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
        smsAnswerRecord.setQuestionSource("BANK");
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

    /**
     * 对AI个性化生成的题目进行AI分析
     * @param userId
     * @param request
     * @return
     */
    private AiScoreResponse aiAnswerEvaluation(Long userId, SubmitAnswerRequest request) {
        // 1. 调用 Question Service 获取题目
        Long questionId = request.getQuestionId();
        SmsGeneratedQuestion question = smsGeneratedQuestionService.getPracticeQuestionByUserId(userId, questionId);
        if(question == null || question.getId() == null ){
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "ai个性化题库服务返回异常"
            );
        }

        // 2. 组装 AI 评分请求
        AiScoreRequest aiScoreRequest = new AiScoreRequest();
        aiScoreRequest.setQuestion(question.getTitle());
        aiScoreRequest.setReferenceAnswer(question.getReferenceAnswer());
        aiScoreRequest.setUserAnswer(request.getUserAnswer());

        // 3. 调用 Python AI Service
        // 调用接口前先额度校验，额度不够直接退出
        aiRequestGuard.acquire(userId, AiAction.SCORE);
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
        smsAnswerRecord.setQuestionId(question.getId());
        smsAnswerRecord.setQuestionSource("AI");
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

    /**
     * 根据题目ID获取答题历史记录
     * @param userId
     * @param request
     * @return
     */
    @Override
    public List<SmsAnswerRecord> getAnswerRecordById(
            Long userId, AiScoreHistoryRequest request) {

        return smsAnswerRecordMapper.selectList(
                new LambdaQueryWrapper<SmsAnswerRecord>()
                        .eq(SmsAnswerRecord::getUserId, userId)
                        .eq(SmsAnswerRecord::getQuestionSource, request.getQuestionSource())
                        .eq(SmsAnswerRecord::getQuestionId, request.getId())
                        .orderByDesc(SmsAnswerRecord::getCreateTime)
                        .orderByDesc(SmsAnswerRecord::getId)
        );
    }

    /**
     * 获取用户答题概况
     * @param userId
     * @return
     */
    @Override
    public AnswerOverviewVO getAnswerOverview(Long userId) {

        Map<String, Object> data =
                smsAnswerRecordMapper.selectAnswerOverview(userId);

        AnswerOverviewVO result = new AnswerOverviewVO();

        result.setTotalAnswers(
                getLong(data, "totalAnswers")
        );

        result.setAverageScore(
                getDecimal(data, "averageScore")
        );

        result.setHighestScore(
                getInteger(data, "highestScore")
        );

        result.setLowestScore(
                getInteger(data, "lowestScore")
        );

        result.setCorrectnessRate(
                getDecimal(data, "correctnessRate")
        );

        result.setCompletenessRate(
                getDecimal(data, "completenessRate")
        );

        result.setLogicRate(
                getDecimal(data, "logicRate")
        );

        result.setExpressionRate(
                getDecimal(data, "expressionRate")
        );

        return result;
    }

    /**
     * 获取用户知识点统计
     * @param userId
     * @return
     */
    @Override
    public KnowledgeAnalysisVO getKnowledgeAnalysis(Long userId) {
        List<SmsAnswerRecord> smsAnswerRecords = smsAnswerRecordMapper.selectUserEvaluationRecords(userId);
        // 按创建时间降序：最新的排在前面
        smsAnswerRecords.sort(
                Comparator.comparing(
                        SmsAnswerRecord::getCreateTime,
                        Comparator.nullsLast(Comparator.reverseOrder())
                )
        );

        Map<String, KnowledgePointVO> knowledgeMap = new HashMap<>();
        Map<String, Set<String>> questionMap = new HashMap<>();

        // 遍历用户所有的答题记录
        for(SmsAnswerRecord smsAnswerRecord : smsAnswerRecords){
            String json = (String) smsAnswerRecord.getEvaluationResult();
            if (json == null || json.isBlank()) {
                continue;
            }
            try{
                JsonNode root = objectMapper.readTree(json);
                JsonNode missingKnowledge =
                        root.get("missing_knowledge");
                if (missingKnowledge == null
                        || !missingKnowledge.isArray()) {
                    continue;
                }

                // 遍历遗漏知识点
                Set<String> knowledgeSet = new HashSet<>();
                for (JsonNode item : missingKnowledge) {
                    String knowledge = item.asText().trim();
                    if (knowledge.isEmpty()) {
                        continue;
                    }
                    knowledgeSet.add(knowledge);
                }

                for (String knowledge : knowledgeSet) {
                    KnowledgePointVO point = knowledgeMap.computeIfAbsent(
                            knowledge,
                            key -> {
                                KnowledgePointVO vo = new KnowledgePointVO();
                                vo.setKnowledge(key);
                                vo.setOccurrenceCount(0L);
                                vo.setQuestionCount(0L);
                                vo.setLastOccurrenceTime(smsAnswerRecord.getCreateTime());
                                return vo;
                            }
                    );
                    // 记录知识点出现次数
                    point.setOccurrenceCount(point.getOccurrenceCount() + 1);

                    // 记录题目出现次数，防止用户多次回答同一个题目中出现同样的知识点
                    Set<String> questionSet = questionMap.computeIfAbsent(
                            knowledge,
                            key -> new HashSet<String>()
                    );
                    questionSet.add(smsAnswerRecord.getQuestionSource()+":"+smsAnswerRecord.getQuestionId());
                }

            }catch (Exception e) {
                throw new IllegalStateException(
                        "解析历史 AI 评分结果失败，recordId="
                                + smsAnswerRecord.getId(),
                        e
                );
            }
        }
        for(String knowledge : knowledgeMap.keySet()){
            KnowledgePointVO point = knowledgeMap.get(knowledge);
            point.setQuestionCount(
                    (long) questionMap.get(knowledge).size()
            );
        }

        KnowledgeAnalysisVO knowledgeAnalysisVO = new KnowledgeAnalysisVO();
        List<KnowledgePointVO> knowledgePointVOList = new ArrayList<>();
        Long total_num = 0L;
        for (KnowledgePointVO knowledgePointVO : knowledgeMap.values()){
            knowledgePointVOList.add(knowledgePointVO);
            total_num++;
        }
        knowledgePointVOList.sort(
                Comparator.comparing(KnowledgePointVO::getOccurrenceCount)
                        .reversed()
        );
        knowledgeAnalysisVO.setKnowledgePoints(knowledgePointVOList);
        knowledgeAnalysisVO.setTotalKnowledgePoints(total_num);
        return knowledgeAnalysisVO;
    }

    // ==========================================
    // 6. 处理 SQL 查询结果中的空值
    // ==========================================

    private Long getLong(
            Map<String, Object> data,
            String key
    ) {

        Object value = data.get(key);

        return value == null
                ? 0L
                : ((Number) value).longValue();
    }


    private Integer getInteger(
            Map<String, Object> data,
            String key
    ) {

        Object value = data.get(key);

        return value == null
                ? 0
                : ((Number) value).intValue();
    }


    private BigDecimal getDecimal(
            Map<String, Object> data,
            String key
    ) {

        Object value = data.get(key);

        if (value == null) {
            return BigDecimal.ZERO;
        }

        return new BigDecimal(value.toString())
                .setScale(2, RoundingMode.HALF_UP);
    }
}

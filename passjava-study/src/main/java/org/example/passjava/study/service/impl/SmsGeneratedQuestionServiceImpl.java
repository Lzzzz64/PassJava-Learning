package org.example.passjava.study.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.passjava.study.component.AiRequestGuard;
import org.example.passjava.study.dto.AiPracticeRequest;
import org.example.passjava.study.dto.AiPracticeResponse;
import org.example.passjava.study.dto.SubmitPracticeRequest;
import org.example.passjava.study.entity.SmsGeneratedQuestion;
import org.example.passjava.study.enums.AiAction;
import org.example.passjava.study.feign.AiPracticeFeignClient;
import org.example.passjava.study.service.SmsAiDailyUsageService;
import org.example.passjava.study.service.SmsGeneratedQuestionService;
import org.example.passjava.study.mapper.SmsGeneratedQuestionMapper;
import org.example.passjava.study.vo.GeneratedQuestionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static com.alibaba.nacos.common.utils.JacksonUtils.toJson;

/**
* @author 123456
* @description 针对表【sms_generated_question(AI个性化专项练习题)】的数据库操作Service实现
* @createDate 2026-12-09 15:30:50
*/
@Service
public class SmsGeneratedQuestionServiceImpl extends ServiceImpl<SmsGeneratedQuestionMapper, SmsGeneratedQuestion>
    implements SmsGeneratedQuestionService{
    @Autowired
    private SmsAiDailyUsageService smsAiDailyUsageService;
    @Autowired
    private AiPracticeFeignClient aiPracticeFeignClient;
    @Autowired
    private SmsGeneratedQuestionMapper smsGeneratedQuestionMapper;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private AiRequestGuard aiRequestGuard;
    /**
     * AI个性化专项练习题
     * @param userId
     * @param request
     * @return
     */
    @Override
    public List<GeneratedQuestionVO> generatePractice(Long userId, SubmitPracticeRequest request) {
        // 1. 组装 AI 出题请求
        AiPracticeRequest aiRequest = new AiPracticeRequest();
        aiRequest.setKnowledge(request.getKnowledge().trim());
        aiRequest.setDifficulty(request.getDifficulty());
        aiRequest.setCount(request.getCount());

        // 2. 调用 AI 接口，获取个性化题目结果
        // 调用接口前先额度校验，额度不够直接退出
        aiRequestGuard.acquire(userId, AiAction.ADVISOR);
        AiPracticeResponse response = aiPracticeFeignClient.generate(aiRequest);

        // 3. 将生成的个性化题目保存到数据库中
        List<GeneratedQuestionVO> generatedQuestionVOS = savePracticeQuestion(response, userId);

        return generatedQuestionVOS;
    }

    /**
     * 获取全部AI个性化专项练习题
     * @param userId
     * @return
     */
    @Override
    public List<SmsGeneratedQuestion> getPracticeQuestionList(Long userId) {
        return smsGeneratedQuestionMapper.selectList(
                new LambdaQueryWrapper<SmsGeneratedQuestion>()
                        .eq(SmsGeneratedQuestion::getUserId, userId)
                        .orderByDesc(SmsGeneratedQuestion::getCreateTime)
        );
    }

    /**
     * 根据题目ID获取AI个性化专项练习题
     * @param userId
     * @param id
     * @return
     */
    @Override
    public SmsGeneratedQuestion getPracticeQuestionByUserId(Long userId, Long id) {
        return smsGeneratedQuestionMapper.selectOne(
                new LambdaQueryWrapper<SmsGeneratedQuestion>()
                        .eq(SmsGeneratedQuestion::getUserId, userId)
                        .eq(SmsGeneratedQuestion::getId, id)
        );
    }

    public List<GeneratedQuestionVO> savePracticeQuestion(AiPracticeResponse response, Long userId){
        // 1. 校验整体响应
        if (response == null
                || response.getQuestions() == null
                || response.getSources() == null
                || response.getTotal() == null
                || response.getQuestions().isEmpty()
                || response.getQuestions().size() > 5
                || response.getTotal()
                != response.getQuestions().size()
                || response.getKnowledge() == null
                || response.getKnowledge().isBlank()
                || response.getKnowledge().length() > 200
                || response.getDifficulty() == null
                || !Set.of("easy", "medium", "hard")
                .contains(response.getDifficulty())) {

            throw new IllegalStateException(
                    "AI专项题目数据不合法"
            );
        }

        int total = response.getTotal();
        List<AiPracticeResponse.GeneratedQuestion> questions = response.getQuestions();

        // 2. 将生成的题目封装成数据库对象
        List<SmsGeneratedQuestion> smsGeneratedQuestions = new ArrayList<>();

        for (int i = 0; i < total; i++) {
            AiPracticeResponse.GeneratedQuestion question = questions.get(i);

            if (question == null
                    || question.getTitle() == null
                    || question.getTitle().isBlank()
                    || question.getTitle().length() > 2000
                    || question.getReferenceAnswer() == null
                    || question.getReferenceAnswer().isBlank()
                    || question.getReferenceAnswer().length() > 5000
                    || question.getExplanation() == null
                    || question.getExplanation().isBlank()
                    || question.getKnowledgePoints() == null
                    || question.getKnowledgePoints().isEmpty()
                    || question.getSourceIds() == null
                    || question.getSourceIds().isEmpty()) {

                throw new IllegalStateException(
                        "AI生成题目缺少必要内容"
                );
            }


            // 找到当前题目实际引用的知识来源
            List<AiPracticeResponse.KnowledgeSource> sources =
                    response.getSources()
                            .stream()
                            .filter(source ->
                                    question.getSourceIds()
                                            .contains(
                                                    source.getSourceId()
                                            )
                            )
                            .toList();
            if (sources.isEmpty()) {

                throw new IllegalStateException(
                        "AI生成题目缺少有效知识来源"
                );
            }

            SmsGeneratedQuestion smsGeneratedQuestion = new SmsGeneratedQuestion();
            smsGeneratedQuestion.setUserId(userId);
            smsGeneratedQuestion.setTitle(question.getTitle());
            smsGeneratedQuestion.setReferenceAnswer(question.getReferenceAnswer());
            smsGeneratedQuestion.setExplanation(question.getExplanation());
            smsGeneratedQuestion.setTargetKnowledge(response.getKnowledge());
            smsGeneratedQuestion.setDifficulty(response.getDifficulty());
            try{
                smsGeneratedQuestion.setKnowledgePoints(objectMapper.writeValueAsString(question.getKnowledgePoints()));
            }
            catch (JsonProcessingException e) {
                throw new RuntimeException("考察知识点序列化失败", e);
            }
            try{
                smsGeneratedQuestion.setSources(objectMapper.writeValueAsString(sources));
            }
            catch (JsonProcessingException e) {
                throw new RuntimeException("知识来源序列化失败", e);
            }
            Date date = new Date();
            smsGeneratedQuestion.setCreateTime(date);
            smsGeneratedQuestion.setUpdateTime(date);

            smsGeneratedQuestions.add(smsGeneratedQuestion);
        }
        // 3. 使用短事务统一保存本次生成的题目，确保全部都可以插入数据库
        transactionTemplate.executeWithoutResult(status -> {
            for (SmsGeneratedQuestion smsGeneratedQuestion : smsGeneratedQuestions) {
                if (smsGeneratedQuestionMapper.insert(smsGeneratedQuestion) != 1) {
                    throw new IllegalStateException(
                            "专项练习题保存失败"
                    );
                }
            }
        });

        // 4. 封装返回给前端的对象
        List<GeneratedQuestionVO> generatedQuestions = new ArrayList<>();
        for(SmsGeneratedQuestion smsGeneratedQuestion : smsGeneratedQuestions ){
            GeneratedQuestionVO generatedQuestionVO = new GeneratedQuestionVO();
            generatedQuestionVO.setId(smsGeneratedQuestion.getId());
            generatedQuestionVO.setDifficulty(smsGeneratedQuestion.getDifficulty());
            generatedQuestionVO.setTitle(smsGeneratedQuestion.getTitle());
            generatedQuestionVO.setTargetKnowledge(smsGeneratedQuestion.getTargetKnowledge());
            generatedQuestionVO.setCreateTime(smsGeneratedQuestion.getCreateTime());
            generatedQuestions.add(generatedQuestionVO);
        }
        return generatedQuestions;
    }
}





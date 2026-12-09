package org.example.passjava.study.service;

import org.example.passjava.study.dto.SubmitPracticeRequest;
import org.example.passjava.study.entity.SmsGeneratedQuestion;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.passjava.study.vo.GeneratedQuestionVO;

import java.util.List;

/**
* @author 123456
* @description 针对表【sms_generated_question(AI个性化专项练习题)】的数据库操作Service
* @createDate 2026-12-09 15:30:50
*/
public interface SmsGeneratedQuestionService extends IService<SmsGeneratedQuestion> {
    List<GeneratedQuestionVO> generatePractice(Long userId, SubmitPracticeRequest request);
    List<SmsGeneratedQuestion> getPracticeQuestionList(Long userId);
    SmsGeneratedQuestion getPracticeQuestionByUserId(Long userId, Long id);
}

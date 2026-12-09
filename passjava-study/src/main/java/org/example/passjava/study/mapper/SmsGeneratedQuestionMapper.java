package org.example.passjava.study.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.passjava.study.entity.SmsGeneratedQuestion;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author 123456
* @description 针对表【sms_generated_question(AI个性化专项练习题)】的数据库操作Mapper
* @createDate 2026-12-09 15:30:50
* @Entity org.example.passjava.study.entity.SmsGeneratedQuestion
*/
@Mapper
public interface SmsGeneratedQuestionMapper extends BaseMapper<SmsGeneratedQuestion> {

}





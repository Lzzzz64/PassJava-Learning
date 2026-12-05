package org.example.passjava.study.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.passjava.study.entity.SmsAnswerRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author 123456
* @description 针对表【sms_answer_record(用户AI答题记录)】的数据库操作Mapper
* @createDate 2026-12-05 15:30:33
* @Entity org.example.passjava.study.entity.SmsAnswerRecord
*/
@Mapper
public interface SmsAnswerRecordMapper extends BaseMapper<SmsAnswerRecord> {

}





package org.example.passjava.question.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.example.passjava.question.entity.QmsQuestion;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author 123456
* @description 针对表【qms_question】的数据库操作Mapper
* @createDate 2026-10-19 14:55:51
* @Entity org.example.passjava.question.entity.QmsQuestion
*/
@Mapper
public interface QmsQuestionMapper extends BaseMapper<QmsQuestion> {

}





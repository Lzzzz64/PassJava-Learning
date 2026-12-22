package org.example.passjava.study.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.passjava.study.entity.SmsAiQuotaResetLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.time.LocalDate;

/**
* @author 123456
* @description 针对表【sms_ai_quota_reset_log(管理员AI额度重置日志表)】的数据库操作Mapper
* @createDate 2026-12-22 15:39:02
* @Entity org.example.passjava.study.entity.SmsAiQuotaResetLog
*/
@Mapper
public interface SmsAiQuotaResetLogMapper extends BaseMapper<SmsAiQuotaResetLog> {

}





package org.example.passjava.study.vo;

import lombok.Data;

import java.util.Date;

@Data
public class SmsStudyRecordVO {
    private Long questionId;
    private Integer count;
    private Date time;
}

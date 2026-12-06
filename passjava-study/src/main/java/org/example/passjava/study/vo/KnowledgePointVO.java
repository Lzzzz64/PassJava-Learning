package org.example.passjava.study.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
public class KnowledgePointVO {

    /**
     * 知识点名称
     */
    private String knowledge;

    /**
     * 出现次数
     */
    private Long occurrenceCount;

    /**
     * 涉及题目数量
     */
    private Long questionCount;

    /**
     * 最近出现时间
     */
    private Date lastOccurrenceTime;
}
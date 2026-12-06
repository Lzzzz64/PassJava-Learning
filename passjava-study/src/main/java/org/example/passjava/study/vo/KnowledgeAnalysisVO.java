package org.example.passjava.study.vo;

import lombok.Data;

import java.util.List;

@Data
public class KnowledgeAnalysisVO {

    /**
     * 不同知识点数量
     */
    private Long totalKnowledgePoints;

    /**
     * 知识点统计
     */
    private List<KnowledgePointVO> knowledgePoints;
}
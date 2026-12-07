package org.example.passjava.study.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class AiProfileRequest {

    private AnswerOverview overview;

    @JsonProperty("knowledge_analysis")
    private KnowledgeAnalysis knowledgeAnalysis;

    @Data
    public static class AnswerOverview{
        private Long totalAnswers;

        private BigDecimal averageScore;

        private Integer highestScore;

        private Integer lowestScore;

        private BigDecimal correctnessRate;

        private BigDecimal completenessRate;

        private BigDecimal logicRate;

        private BigDecimal expressionRate;
    }

    @Data
    public static class KnowledgePoint{
        private String knowledge;

        private Long occurrenceCount;

        private Long questionCount;

        private Date lastOccurrenceTime;

    }

    @Data
    public static class KnowledgeAnalysis{
        private Long totalKnowledgePoints;

        private List<KnowledgePoint> knowledgePoints;
    }
}

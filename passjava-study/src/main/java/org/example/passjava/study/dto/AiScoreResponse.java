package org.example.passjava.study.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class AiScoreResponse {
    @JsonProperty("total_score")
    private int totalScore;
    private AiScoreDimension correctness;
    private AiScoreDimension completeness;
    private AiScoreDimension logic;
    private AiScoreDimension expression;
    private List<String> strengths;
    private List<String> weaknesses;
    @JsonProperty("missing_knowledge")
    private List<String> missingKnowledge;
    private String suggestion;
    @JsonProperty("reference_response")
    private String referenceResponse;
}
